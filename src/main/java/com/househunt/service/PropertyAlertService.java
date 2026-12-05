package com.househunt.service;

import com.househunt.model.entity.*;
import com.househunt.model.enums.NotificationType;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing property alerts/notifications.
 * When a landlord posts a new property, this service:
 * 1. Finds tenants whose preferences match the property (location, budget,
 * property type)
 * 2. Creates PropertyAlert records for matching tenants
 * 3. Sends real-time WebSocket notifications
 * 4. Sends WhatsApp notifications if tenant has opted in
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyAlertService {

    private final PropertyAlertRepository propertyAlertRepository;
    private final PropertyRepository propertyRepository;
    private final TenantPreferredLocationRepository tenantPreferredLocationRepository;
    private final PropertyLocationRepository propertyLocationRepository;
    private final TenantProfileRepository tenantProfileRepository;
    private final WebSocketNotificationService webSocketNotificationService;
    private final WhatsAppService whatsAppService;

    /**
     * Process a newly created property and send alerts to matching tenants.
     * Called asynchronously after property creation.
     *
     * @param property The newly created property
     */
    @Async("taskExecutor")
    @Transactional
    public void processNewPropertyAlert(Property property) {
        log.info("Processing property alerts for new property ID: {} - {}", property.getId(), property.getTitle());

        try {
            // Get the property's location IDs
            List<Long> propertyLocationIds = propertyLocationRepository
                    .findLocationIdsByPropertyId(property.getId());

            // Get all active tenant profiles that have notifications enabled
            List<TenantProfile> activeTenants = tenantProfileRepository.findAllActiveWithUser();

            int alertCount = 0;

            for (TenantProfile tenant : activeTenants) {
                // Skip if tenant has disabled property alerts
                if (tenant.getNotifyOnNewProperty() != null && !tenant.getNotifyOnNewProperty()) {
                    continue;
                }

                // Skip if user has disabled property alerts globally
                if (tenant.getUser().getPropertyAlertsEnabled() != null
                        && !tenant.getUser().getPropertyAlertsEnabled()) {
                    continue;
                }

                // Skip if user is not active
                if (!tenant.getUser().getIsActive()) {
                    continue;
                }

                // Check if this tenant matches the property criteria
                if (tenantMatchesProperty(tenant, property, propertyLocationIds)) {
                    // Skip if alert already exists for this tenant-property pair
                    if (propertyAlertRepository.existsByTenantIdAndPropertyId(tenant.getUser().getId(),
                            property.getId())) {
                        continue;
                    }

                    // Create the alert
                    PropertyAlert alert = PropertyAlert.builder()
                            .tenantId(tenant.getUser().getId())
                            .propertyId(property.getId())
                            .alertType("NEW_PROPERTY")
                            .isRead(false)
                            .isSent(false)
                            .notifiedVia("IN_APP")
                            .build();

                    propertyAlertRepository.save(alert);

                    // Send real-time WebSocket notification to tenant
                    sendWebSocketAlert(tenant.getUser().getId(), property);

                    // Send WhatsApp notification if tenant has opted in
                    sendWhatsAppAlert(tenant.getUser().getId(), property);

                    alertCount++;
                }
            }

            log.info("Property alert processing complete for property ID {}. Sent {} alerts.", property.getId(),
                    alertCount);

        } catch (Exception e) {
            log.error("Error processing property alerts for property ID {}: {}", property.getId(), e.getMessage(), e);
        }
    }

    /**
     * Check if a tenant's requirements match a property based on:
     * - Preferred locations
     * - Budget range (min/max budget)
     * - Property type (implicitly through location-based filtering)
     */
    private boolean tenantMatchesProperty(TenantProfile tenant, Property property, List<Long> propertyLocationIds) {
        // 1. Check location match - property must be in one of tenant's preferred
        // locations
        List<Long> preferredLocationIds = tenantPreferredLocationRepository
                .findLocationIdsByTenantId(tenant.getUser().getId());

        if (preferredLocationIds == null || preferredLocationIds.isEmpty()) {
            return false; // Tenant has no preferences set, skip
        }

        boolean locationMatch = propertyLocationIds.stream()
                .anyMatch(preferredLocationIds::contains);

        if (!locationMatch) {
            return false;
        }

        // 2. Check budget match - property rent should be within tenant's budget range
        if (tenant.getMinBudget() != null || tenant.getMaxBudget() != null) {
            BigDecimal rent = property.getRentAmount();

            if (tenant.getMinBudget() != null && rent.compareTo(BigDecimal.valueOf(tenant.getMinBudget())) < 0) {
                return false; // Property is below minimum budget
            }

            if (tenant.getMaxBudget() != null && rent.compareTo(BigDecimal.valueOf(tenant.getMaxBudget())) > 0) {
                return false; // Property exceeds maximum budget
            }
        }

        // All checks passed - this property matches the tenant's requirements
        return true;
    }

    /**
     * Send real-time WebSocket notification to a tenant about a new matching
     * property
     */
    private void sendWebSocketAlert(Long tenantId, Property property) {
        try {
            webSocketNotificationService.sendPropertyAlert(tenantId, property);
            log.debug("WebSocket property alert sent to tenant: {} for property: {}", tenantId, property.getId());
        } catch (Exception e) {
            log.warn("Failed to send WebSocket property alert to tenant {}: {}", tenantId, e.getMessage());
        }
    }

    /**
     * Send WhatsApp notification about a new matching property if tenant has opted
     * in
     */
    private void sendWhatsAppAlert(Long userId, Property property) {
        try {
            String message = String.format(
                    "🏠 *New Property Match!*\n\n" +
                            "A new property matching your preferences has been posted:\n\n" +
                            "*%s*\n" +
                            "📍 %s, %s %s\n" +
                            "💰 ₦%.2f/month\n" +
                            "🛏️ %d bed | 🛁 %.1f bath\n\n" +
                            "Check it out now on HouseHunt!",
                    property.getTitle(),
                    property.getAddressLine1(),
                    property.getCity(),
                    property.getState(),
                    property.getRentAmount(),
                    property.getBedrooms(),
                    property.getBathrooms());

            whatsAppService.sendMessageAsync(userId, message, NotificationType.NEW_PROPERTY_ALERT);
            log.debug("WhatsApp property alert queued for user: {} for property: {}", userId, property.getId());
        } catch (Exception e) {
            log.warn("Failed to queue WhatsApp property alert for user {}: {}", userId, e.getMessage());
        }
    }

    /**
     * Get all alerts for a tenant, ordered by most recent first
     */
    public List<PropertyAlert> getAlertsByTenantId(Long tenantId) {
        return propertyAlertRepository.findByTenantIdOrderByCreatedAtDesc(tenantId);
    }

    /**
     * Get unread alerts for a tenant
     */
    public List<PropertyAlert> getUnreadAlertsByTenantId(Long tenantId) {
        return propertyAlertRepository.findUnreadByTenantId(tenantId);
    }

    /**
     * Get count of unread alerts for a tenant
     */
    public long getUnreadAlertCount(Long tenantId) {
        return propertyAlertRepository.countUnreadByTenantId(tenantId);
    }

    /**
     * Mark a single alert as read
     */
    @Transactional
    public void markAlertAsRead(Long alertId, Long tenantId) {
        PropertyAlert alert = propertyAlertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found with id: " + alertId));

        if (!alert.getTenantId().equals(tenantId)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        alert.markAsRead();
        propertyAlertRepository.save(alert);
        log.info("Alert {} marked as read by tenant {}", alertId, tenantId);
    }

    /**
     * Mark all alerts as read for a tenant
     */
    @Transactional
    public void markAllAlertsAsRead(Long tenantId) {
        int updated = propertyAlertRepository.markAllAsReadByTenantId(tenantId, LocalDateTime.now());
        log.info("Marked {} alerts as read for tenant {}", updated, tenantId);
    }

    /**
     * Get the property associated with an alert
     */
    public Property getAlertProperty(Long alertId, Long tenantId) {
        PropertyAlert alert = propertyAlertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found with id: " + alertId));

        if (!alert.getTenantId().equals(tenantId)) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        return propertyRepository.findById(alert.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found with id: " + alert.getPropertyId()));
    }
}