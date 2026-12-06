package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.*;
import com.househunt.model.enums.WhatsAppDeliveryStatus;
import com.househunt.model.enums.WhatsAppNotificationType;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Central WhatsApp notification engine for the whole HouseHunta platform.
 *
 * <p>Callable from any module. Respects WhatsApp enablement, per-user consent
 * and per-user preferences, de-duplicates by event id, and persists a durable
 * queue row (processed asynchronously by {@link WhatsAppNotificationQueueProcessor}).</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppNotificationService {

    private final UserRepository userRepository;
    private final WhatsAppContactRepository contactRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;
    private final WhatsAppNotificationRepository notificationRepository;
    private final WhatsAppNotificationQueueRepository queueRepository;
    private final WhatsAppTemplateService templateService;
    private final WhatsAppRecipientRouter recipientRouter;
    private final PropertyRepository propertyRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final LandlordProfileRepository landlordProfileRepository;
    private final ObjectMapper objectMapper;
    private final WhatsAppAdminSettingsService adminSettingsService;

    @Value("${whatsapp.enabled:true}")
    private boolean whatsappEnabled;

    @Value("${app.platform-url:http://localhost:8080}")
    private String platformUrl;

    // ============================================================
    // GENERIC ENTRY POINT
    // ============================================================

    /**
     * Queue a notification for a single recipient.
     *
     * @return true if a new notification was queued, false if suppressed/duplicate.
     */
    @Transactional
    public boolean notify(WhatsAppNotificationType type,
                          Long recipientUserId,
                          String templateKey,
                          Map<String, String> variables,
                          Long propertyId,
                          Long matchId,
                          Long inspectionId) {
        if (!whatsappEnabled) {
            log.debug("WhatsApp disabled; skipping {}", type);
            return false;
        }
        if (!adminSettingsService.isEventEnabled(type)) {
            log.debug("Event type {} disabled globally; skipping", type);
            return false;
        }
        if (recipientUserId == null) {
            log.debug("No recipient for {}", type);
            return false;
        }

        User user = userRepository.findById(recipientUserId).orElse(null);
        if (user == null) {
            log.warn("Recipient user not found: {}", recipientUserId);
            return false;
        }

        // Consent + preference gate
        if (!isAllowed(user, type)) {
            recordSuppressed(type, recipientUserId, user.getWhatsappNumber(), templateKey, variables,
                    propertyId, matchId, inspectionId);
            log.debug("Notification {} suppressed for user {} (consent/preference)", type, recipientUserId);
            return false;
        }

        Map<String, String> vars = new HashMap<>(variables == null ? Map.of() : variables);
        vars.putIfAbsent("name", nameOf(recipientUserId));
        vars.putIfAbsent("platform_url", platformUrl);

        String eventId = buildEventId(type, recipientUserId, propertyId, matchId, inspectionId, vars);

        // Idempotency: never create duplicates
        if (notificationRepository.existsByEventId(eventId) || queueRepository.existsByEventId(eventId)) {
            log.debug("Duplicate notification ignored: {}", eventId);
            return false;
        }

        String paramsJson = toJson(vars);
        String phone = user.getWhatsappNumber();

        WhatsAppNotification notification = WhatsAppNotification.builder()
                .eventId(eventId)
                .recipientUserId(recipientUserId)
                .recipientPhone(phone)
                .notificationType(type)
                .templateName(templateKey)
                .messageParameters(paramsJson)
                .relatedPropertyId(propertyId)
                .relatedMatchId(matchId)
                .relatedInspectionId(inspectionId)
                .deliveryStatus(WhatsAppDeliveryStatus.QUEUED)
                .build();
        notificationRepository.save(notification);

        WhatsAppNotificationQueue job = WhatsAppNotificationQueue.builder()
                .eventId(eventId)
                .recipientUserId(recipientUserId)
                .notificationType(type)
                .templateName(templateKey)
                .messageParameters(paramsJson)
                .relatedPropertyId(propertyId)
                .relatedMatchId(matchId)
                .relatedInspectionId(inspectionId)
                .status("PENDING")
                .availableAt(LocalDateTime.now())
                .build();
        queueRepository.save(job);

        log.info("Queued WhatsApp {} for user {}", type, recipientUserId);
        return true;
    }

    /** Notify all stakeholders of a property (owner + assigned agent), de-duplicated. */
    @Transactional
    public int notifyPropertyStakeholders(WhatsAppNotificationType type,
                                          Long propertyId,
                                          String templateKey,
                                          Map<String, String> variables) {
        int sent = 0;
        for (Long userId : recipientRouter.propertyStakeholders(propertyId)) {
            if (notify(type, userId, templateKey, variables, propertyId, null, null))
                sent++;
        }
        return sent;
    }

    // ============================================================
    // CONVENIENCE METHODS (wired to domain events)
    // ============================================================

    @Transactional
    public void welcome(Long userId) {
        notify(WhatsAppNotificationType.WELCOME, userId, "welcome", Map.of(), null, null, null);
    }

    @Transactional
    public void profileCompleted(Long userId) {
        notify(WhatsAppNotificationType.PROFILE_COMPLETED, userId, "profile_completed", Map.of(), null, null, null);
    }

    @Transactional
    public void propertyLiked(Long propertyId, Long tenantId) {
        Map<String, String> vars = propertyVars(propertyId);
        vars.put("renter_name", nameOf(tenantId));
        vars.put("dashboard_url", platformUrl + "/landlord/matched-tenants.html");
        notifyPropertyStakeholders(WhatsAppNotificationType.PROPERTY_LIKE, propertyId, "property_like_owner", vars);
    }

    @Transactional
    public void matchCreated(Long propertyId, Long tenantId, Long matchId) {
        Map<String, String> vars = propertyVars(propertyId);
        vars.put("match_url", platformUrl + "/tenant/my-matches.html");
        notify(WhatsAppNotificationType.PROPERTY_MATCH, tenantId, "property_match_tenant", vars, propertyId, matchId, null);

        Map<String, String> ownerVars = propertyVars(propertyId);
        ownerVars.put("renter_name", nameOf(tenantId));
        ownerVars.put("dashboard_url", platformUrl + "/landlord/matched-tenants.html");
        notifyPropertyStakeholders(WhatsAppNotificationType.PROPERTY_MATCH, propertyId, "property_match_owner", ownerVars);
    }

    @Transactional
    public void newMessage(Long receiverId, String senderName, String propertyTitle, Long conversationId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("sender_name", senderName);
        vars.put("property_name", propertyTitle);
        vars.put("conversation_url", platformUrl + "/tenant/chat.html?matchId=" + conversationId);
        notify(WhatsAppNotificationType.NEW_MESSAGE, receiverId, "new_message", vars, null, null, null);
    }

    @Transactional
    public void inspectionRequested(Long propertyId, Long tenantId, String date, String time) {
        Map<String, String> ownerVars = propertyVars(propertyId);
        ownerVars.put("renter_name", nameOf(tenantId));
        ownerVars.put("inspection_date", date);
        ownerVars.put("inspection_time", time);
        notifyPropertyStakeholders(WhatsAppNotificationType.INSPECTION_REQUESTED, propertyId,
                "inspection_requested_owner", ownerVars);

        Map<String, String> tenantVars = propertyVars(propertyId);
        tenantVars.put("inspection_date", date);
        tenantVars.put("inspection_time", time);
        notify(WhatsAppNotificationType.INSPECTION_REQUESTED, tenantId, "inspection_requested_tenant",
                tenantVars, propertyId, null, null);
    }

    @Transactional
    public void inspectionConfirmed(Long propertyId, Long recipientUserId, String date, String time) {
        Map<String, String> vars = propertyVars(propertyId);
        vars.put("inspection_date", date);
        vars.put("inspection_time", time);
        notify(WhatsAppNotificationType.INSPECTION_CONFIRMED, recipientUserId, "inspection_confirmed",
                vars, propertyId, null, null);
    }

    @Transactional
    public void inspectionRescheduled(Long propertyId, Long recipientUserId, String date, String time) {
        Map<String, String> vars = propertyVars(propertyId);
        vars.put("inspection_date", date);
        vars.put("inspection_time", time);
        notify(WhatsAppNotificationType.INSPECTION_RESCHEDULED, recipientUserId, "inspection_rescheduled",
                vars, propertyId, null, null);
    }

    @Transactional
    public void inspectionCancelled(Long propertyId, Long recipientUserId) {
        Map<String, String> vars = propertyVars(propertyId);
        notify(WhatsAppNotificationType.INSPECTION_CANCELLED, recipientUserId, "inspection_cancelled",
                vars, propertyId, null, null);
    }

    @Transactional
    public void propertyPublished(Long propertyId) {
        Long owner = recipientRouter.ownerId(propertyId);
        Map<String, String> vars = propertyVars(propertyId);
        notify(WhatsAppNotificationType.PROPERTY_PUBLISHED, owner, "property_published", vars, propertyId, null, null);
    }

    @Transactional
    public void propertyApproved(Long propertyId) {
        Long owner = recipientRouter.ownerId(propertyId);
        notify(WhatsAppNotificationType.PROPERTY_APPROVED, owner, "property_approved",
                propertyVars(propertyId), propertyId, null, null);
    }

    @Transactional
    public void propertyRejected(Long propertyId) {
        Long owner = recipientRouter.ownerId(propertyId);
        notify(WhatsAppNotificationType.PROPERTY_REJECTED, owner, "property_rejected",
                propertyVars(propertyId), propertyId, null, null);
    }

    @Transactional
    public void listingExpiry(Long propertyId) {
        Long owner = recipientRouter.ownerId(propertyId);
        notify(WhatsAppNotificationType.LISTING_EXPIRY, owner, "listing_expiry",
                propertyVars(propertyId), propertyId, null, null);
    }

    @Transactional
    public void agentAssigned(Long propertyId, Long agentUserId) {
        notify(WhatsAppNotificationType.AGENT_ASSIGNED, agentUserId, "agent_assigned",
                propertyVars(propertyId), propertyId, null, null);
    }

    // ============================================================
    // HELPERS
    // ============================================================

    private boolean isAllowed(User user, WhatsAppNotificationType type) {
        if (Boolean.TRUE.equals(user.getWhatsappOptOut()))
            return false; // explicit opt-out
        if (!Boolean.TRUE.equals(user.getWhatsappOptIn()))
            return false; // must have opted in / provided number

        WhatsAppContact contact = contactRepository.findByUserId(user.getId()).orElse(null);
        if (contact != null) {
            if (Boolean.FALSE.equals(contact.getWhatsappNotificationsEnabled()))
                return false;
            if ("REVOKED".equalsIgnoreCase(contact.getWhatsappConsentStatus()))
                return false;
        }

        UserNotificationPreference pref = preferenceRepository.findByUserId(user.getId()).orElse(null);
        if (pref == null)
            return true; // defaults are enabled
        if (Boolean.FALSE.equals(pref.getWhatsappEnabled()))
            return false;

        return switch (type) {
            case PROPERTY_MATCH -> Boolean.TRUE.equals(pref.getNewMatch());
            case ENQUIRY, PROPERTY_LIKE -> Boolean.TRUE.equals(pref.getNewEnquiry());
            case NEW_MESSAGE -> Boolean.TRUE.equals(pref.getNewMessage());
            case INSPECTION_REQUESTED, INSPECTION_CONFIRMED, INSPECTION_RESCHEDULED,
                 INSPECTION_CANCELLED -> Boolean.TRUE.equals(pref.getInspection());
            case PROPERTY_RECOMMENDATION -> Boolean.TRUE.equals(pref.getPropertyRecommendation());
            case WELCOME, PROFILE_COMPLETED, PROPERTY_PUBLISHED, PROPERTY_APPROVED,
                 PROPERTY_REJECTED, LISTING_EXPIRY, AGENT_ASSIGNED ->
                    Boolean.TRUE.equals(pref.getAccountSecurity());
        };
    }

    private void recordSuppressed(WhatsAppNotificationType type, Long userId, String phone,
                                  String templateKey, Map<String, String> vars,
                                  Long propertyId, Long matchId, Long inspectionId) {
        try {
            notificationRepository.save(WhatsAppNotification.builder()
                    .eventId(buildEventId(type, userId, propertyId, matchId, inspectionId,
                            vars == null ? Map.of() : vars) + ":suppressed")
                    .recipientUserId(userId)
                    .recipientPhone(phone)
                    .notificationType(type)
                    .templateName(templateKey)
                    .messageParameters(toJson(vars))
                    .relatedPropertyId(propertyId)
                    .relatedMatchId(matchId)
                    .relatedInspectionId(inspectionId)
                    .deliveryStatus(WhatsAppDeliveryStatus.SUPPRESSED)
                    .build());
        } catch (Exception e) {
            log.debug("Could not record suppressed notification: {}", e.getMessage());
        }
    }

    private String buildEventId(WhatsAppNotificationType type, Long userId, Long propertyId,
                                Long matchId, Long inspectionId, Map<String, String> vars) {
        String base = type.name() + ":" + userId + ":" + propertyId + ":" + matchId + ":" + inspectionId;
        return base + ":" + Integer.toHexString(vars.hashCode());
    }

    private Map<String, String> propertyVars(Long propertyId) {
        Map<String, String> vars = new HashMap<>();
        if (propertyId == null)
            return vars;
        Property p = propertyRepository.findById(propertyId).orElse(null);
        if (p != null) {
            vars.put("property_name", p.getTitle());
            vars.put("location", (p.getCity() != null ? p.getCity() : "") + ", " + (p.getState() != null ? p.getState() : ""));
            vars.put("rental_price", p.getRentAmount() != null ? "₦" + p.getRentAmount() : "");
        }
        return vars;
    }

    private String nameOf(Long userId) {
        if (userId == null)
            return "";
        TenantProfile tp = tenantProfileRepository.findByUserId(userId).orElse(null);
        if (tp != null && tp.getFirstName() != null)
            return tp.getFirstName();
        LandlordProfile lp = landlordProfileRepository.findByUserId(userId).orElse(null);
        if (lp != null && lp.getFirstName() != null)
            return lp.getFirstName();
        return userRepository.findById(userId).map(u -> u.getEmail() != null ? u.getEmail() : "").orElse("");
    }

    private String toJson(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (Exception e) {
            return null;
        }
    }

    /** Persist a webhook delivery status onto the matching notification. */
    @Transactional
    public void applyDeliveryStatus(String whatsappMessageId, String status) {
        if (whatsappMessageId == null)
            return;
        notificationRepository.findByWhatsappMessageId(whatsappMessageId).ifPresent(n -> {
            switch (status) {
                case "sent" -> n.setDeliveryStatus(WhatsAppDeliveryStatus.SENT);
                case "delivered" -> {
                    n.setDeliveryStatus(WhatsAppDeliveryStatus.DELIVERED);
                    n.setDeliveredAt(LocalDateTime.now());
                }
                case "read" -> {
                    n.setDeliveryStatus(WhatsAppDeliveryStatus.READ);
                    n.setReadAt(LocalDateTime.now());
                }
                case "failed" -> n.setDeliveryStatus(WhatsAppDeliveryStatus.FAILED);
                default -> { }
            }
            notificationRepository.save(n);
        });
    }
}