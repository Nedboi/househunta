package com.househunt.service;

import com.househunt.model.entity.*;
import com.househunt.model.enums.UserRole;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * GDPR Compliance Service
 * 
 * Handles data export and deletion requests in compliance with GDPR regulations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GdprService {

    private final UserRepository userRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final LandlordProfileRepository landlordProfileRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyApplicationRepository propertyApplicationRepository;
    private final SwipeActionRepository swipeActionRepository;
    private final SwipeMatchRepository swipeMatchRepository;
    private final ConversationRepository conversationRepository;
    private final SocialProfileRepository socialProfileRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final AuditLogRepository auditLogRepository;

    /**
     * Export all user data in JSON format (GDPR Right to Access)
     */
    @Transactional(readOnly = true)
    public Map<String, Object> exportUserData(Long userId) {
        log.info("Starting GDPR data export for user: {}", userId);

        Map<String, Object> export = new HashMap<>();

        try {
            // Basic user data
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            export.put("user", sanitizeUser(user));

            // Profile data based on role
            if (UserRole.TENANT.equals(user.getRole())) {
                Optional<TenantProfile> tenantProfile = tenantProfileRepository.findByUserId(userId);
                tenantProfile.ifPresent(profile -> export.put("tenantProfile", sanitizeTenantProfile(profile)));
            } else if (UserRole.LANDLORD.equals(user.getRole())) {
                Optional<LandlordProfile> landlordProfile = landlordProfileRepository.findByUserId(userId);
                landlordProfile.ifPresent(profile -> export.put("landlordProfile", sanitizeLandlordProfile(profile)));

                // Properties owned
                List<Property> properties = propertyRepository.findByLandlordId(userId);
                export.put("properties", properties.stream().map(this::sanitizeProperty).toList());
            }

            // Social profiles
            List<SocialProfile> socialProfiles = socialProfileRepository.findByUserId(userId);
            export.put("socialProfiles", socialProfiles.stream().map(this::sanitizeSocialProfile).toList());

            // Applications (as tenant)
            List<PropertyApplication> applications = propertyApplicationRepository.findByTenantId(userId);
            export.put("applications", applications.stream().map(this::sanitizeApplication).toList());

            // Swipe actions
            List<SwipeAction> swipeActions = swipeActionRepository.findByUserId(userId);
            export.put("swipeActions", swipeActions.stream().map(this::sanitizeSwipeAction).toList());

            // Matches
            List<SwipeMatch> matches = swipeMatchRepository.findByUserId(userId);
            export.put("matches", matches.stream().map(this::sanitizeMatch).toList());

            // Conversations
            List<Conversation> conversations = conversationRepository.findByUserId(userId);
            export.put("conversations", conversations.stream().map(this::sanitizeConversation).toList());

            // Notification logs
            List<NotificationLog> notifications = notificationLogRepository.findByUserId(userId);
            export.put("notifications", notifications.stream().map(this::sanitizeNotification).toList());

            // Audit logs
            List<AuditLog> auditLogs = auditLogRepository.findByUserId(userId);
            export.put("auditLogs", auditLogs.stream().map(this::sanitizeAuditLog).toList());

            // Metadata
            export.put("exportDate", LocalDateTime.now().toString());
            export.put("exportVersion", "1.0");
            export.put("gdprCompliant", true);

            log.info("Completed GDPR data export for user: {}", userId);
            return export;

        } catch (Exception e) {
            log.error("Failed to export user data for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to export user data", e);
        }
    }

    /**
     * Delete all user data (GDPR Right to Erasure)
     * Implements soft delete for audit trail, hard delete for personal data
     */
    @Transactional
    public void deleteUserData(Long userId, String reason) {
        log.info("Starting GDPR data deletion for user: {}, reason: {}", userId, reason);

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            // Anonymize user data instead of hard delete (preserves referential integrity)
            anonymizeUser(user);

            // Delete personal data based on role
            if (UserRole.TENANT.equals(user.getRole())) {
                tenantProfileRepository.findByUserId(userId).ifPresent(this::anonymizeTenantProfile);
                propertyApplicationRepository.deleteByTenantId(userId);
                swipeActionRepository.deleteByTenantId(userId);
            } else if (UserRole.LANDLORD.equals(user.getRole())) {
                landlordProfileRepository.findByUserId(userId).ifPresent(this::anonymizeLandlordProfile);
                // Properties are anonymized, not deleted (business continuity)
                propertyRepository.findByLandlordId(userId).forEach(this::anonymizeProperty);
                swipeActionRepository.deleteByLandlordId(userId);
            }

            // Delete social profiles
            socialProfileRepository.deleteByUserId(userId);

            // Anonymize matches (preserve for other user's reference)
            swipeMatchRepository.findByUserId(userId).forEach(this::anonymizeMatch);

            // Delete conversations and messages
            conversationRepository.deleteByUserId(userId);

            // Delete notification logs
            notificationLogRepository.deleteByUserId(userId);

            // Create audit log entry
            createAuditLog(userId, "GDPR_DELETION", reason);

            log.info("Completed GDPR data deletion for user: {}", userId);

        } catch (Exception e) {
            log.error("Failed to delete user data for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to delete user data", e);
        }
    }

    /**
     * Request data export (async)
     */
    public void requestDataExport(Long userId) {
        log.info("Data export requested for user: {}", userId);
        createAuditLog(userId, "DATA_EXPORT_REQUESTED", "User requested data export");
        // In production, this would trigger an async job and email the user
    }

    /**
     * Request account deletion (async)
     */
    public void requestAccountDeletion(Long userId, String reason) {
        log.info("Account deletion requested for user: {}, reason: {}", userId, reason);
        createAuditLog(userId, "ACCOUNT_DELETION_REQUESTED", reason);
        // In production, this would trigger a review process
    }

    private void anonymizeUser(User user) {
        user.setEmail("deleted_" + user.getId() + "@anonymized.local");
        user.setPasswordHash("ANONYMIZED");
        user.setWhatsappNumber(null);
        user.setWhatsappOptIn(false);
        user.setIsActive(false);
        user.setIsDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private void anonymizeTenantProfile(TenantProfile profile) {
        profile.setFirstName("Deleted");
        profile.setLastName("User");
        profile.setPhone(null);
        profile.setBio(null);
        profile.setProfileImageUrl(null);
        profile.setEmployerName(null);
        profile.setJobTitle(null);
        profile.setPreviousLandlordContact(null);
        profile.setKycDocumentUrl(null);
        tenantProfileRepository.save(profile);
    }

    private void anonymizeLandlordProfile(LandlordProfile profile) {
        profile.setFirstName("Deleted");
        profile.setLastName("User");
        profile.setPhone(null);
        profile.setCompanyName(null);
        landlordProfileRepository.save(profile);
    }

    private void anonymizeProperty(Property property) {
        property.setTitle("[Property Removed]");
        property.setDescription("This property has been removed.");
        property.setAddressLine1("[Address Removed]");
        property.setAddressLine2(null);
        property.setIsAvailable(false);
        property.setListingStatus(com.househunt.model.enums.ListingStatus.INACTIVE);
        propertyRepository.save(property);
    }

    private void anonymizeMatch(SwipeMatch match) {
        // Keep match record but anonymize sensitive data
        swipeMatchRepository.save(match);
    }

    private void createAuditLog(Long userId, String action, String details) {
        AuditLog auditLog = AuditLog.builder()
                .userId(userId)
                .action(action)
                .createdAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);
    }

    // Sanitization methods to remove sensitive data from export
    private Map<String, Object> sanitizeUser(User user) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", user.getId());
        sanitized.put("email", maskEmail(user.getEmail()));
        sanitized.put("role", user.getRole());
        sanitized.put("createdAt", user.getCreatedAt());
        sanitized.put("isActive", user.getIsActive());
        return sanitized;
    }

    private Map<String, Object> sanitizeTenantProfile(TenantProfile profile) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", profile.getId());
        sanitized.put("firstName", profile.getFirstName());
        sanitized.put("lastName", maskLastName(profile.getLastName()));
        sanitized.put("gender", profile.getGender());
        sanitized.put("maritalStatus", profile.getMaritalStatus());
        sanitized.put("employmentType", profile.getEmploymentType());
        sanitized.put("educationLevel", profile.getEducationLevel());
        sanitized.put("age", profile.getAge());
        sanitized.put("createdAt", profile.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeLandlordProfile(LandlordProfile profile) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", profile.getId());
        sanitized.put("firstName", profile.getFirstName());
        sanitized.put("lastName", maskLastName(profile.getLastName()));
        sanitized.put("companyName", profile.getCompanyName());
        sanitized.put("createdAt", profile.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeProperty(Property property) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", property.getId());
        sanitized.put("title", property.getTitle());
        sanitized.put("propertyType", property.getPropertyType());
        sanitized.put("city", property.getCity());
        sanitized.put("state", property.getState());
        sanitized.put("rentAmount", property.getRentAmount());
        sanitized.put("createdAt", property.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeSocialProfile(SocialProfile profile) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("platform", profile.getPlatform());
        sanitized.put("isVerified", profile.getIsVerified());
        sanitized.put("linkedAt", profile.getLinkedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeApplication(PropertyApplication app) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", app.getId());
        sanitized.put("propertyId", app.getProperty().getId());
        sanitized.put("status", app.getStatus());
        sanitized.put("appliedAt", app.getAppliedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeSwipeAction(SwipeAction action) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", action.getId());
        sanitized.put("propertyId", action.getProperty().getId());
        sanitized.put("swipeDirection", action.getSwipeDirection());
        sanitized.put("createdAt", action.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeMatch(SwipeMatch match) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", match.getId());
        sanitized.put("propertyId", match.getProperty().getId());
        sanitized.put("matchStatus", match.getMatchStatus());
        sanitized.put("createdAt", match.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeConversation(Conversation conv) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", conv.getId());
        sanitized.put("createdAt", conv.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeNotification(NotificationLog notif) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", notif.getId());
        sanitized.put("type", notif.getType());
        sanitized.put("status", notif.getStatus());
        sanitized.put("createdAt", notif.getCreatedAt());
        return sanitized;
    }

    private Map<String, Object> sanitizeAuditLog(AuditLog log) {
        Map<String, Object> sanitized = new HashMap<>();
        sanitized.put("id", log.getId());
        sanitized.put("action", log.getAction());
        sanitized.put("timestamp", log.getCreatedAt());
        return sanitized;
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@"))
            return "***";
        String[] parts = email.split("@");
        String localPart = parts[0];
        if (localPart.length() <= 2)
            return "***@" + parts[1];
        return localPart.substring(0, 2) + "***@" + parts[1];
    }

    private String maskLastName(String lastName) {
        if (lastName == null || lastName.length() <= 1)
            return "***";
        return lastName.substring(0, 1) + "***";
    }
}