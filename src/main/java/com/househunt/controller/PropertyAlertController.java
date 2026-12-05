package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.Property;
import com.househunt.model.entity.PropertyAlert;
import com.househunt.service.PropertyAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * REST Controller for managing property alerts/notifications.
 * Tenants receive alerts when a landlord posts a new property matching their
 * preferences (location, budget, property type).
 */
@RestController
@RequestMapping("/api/v1/property-alerts")
@RequiredArgsConstructor
@Slf4j
public class PropertyAlertController {

    private final PropertyAlertService propertyAlertService;

    /**
     * Get all property alerts for the authenticated tenant
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PropertyAlert>>> getAlerts(Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting property alerts for tenant: {}", tenantId);

        List<PropertyAlert> alerts = propertyAlertService.getAlertsByTenantId(tenantId);
        return ResponseEntity.ok(ApiResponse.success("Property alerts retrieved", alerts));
    }

    /**
     * Get unread property alert count for the authenticated tenant
     */
    @GetMapping("/unread/count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting unread property alert count for tenant: {}", tenantId);

        long count = propertyAlertService.getUnreadAlertCount(tenantId);
        return ResponseEntity.ok(ApiResponse.success("Unread count retrieved", count));
    }

    /**
     * Get unread property alerts for the authenticated tenant
     */
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<PropertyAlert>>> getUnreadAlerts(Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting unread property alerts for tenant: {}", tenantId);

        List<PropertyAlert> alerts = propertyAlertService.getUnreadAlertsByTenantId(tenantId);
        return ResponseEntity.ok(ApiResponse.success("Unread property alerts retrieved", alerts));
    }

    /**
     * Mark a single property alert as read
     */
    @PutMapping("/{alertId}/read")
    public ResponseEntity<ApiResponse<Void>> markAlertAsRead(
            @PathVariable Long alertId,
            Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Marking property alert {} as read for tenant: {}", alertId, tenantId);

        propertyAlertService.markAlertAsRead(alertId, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Alert marked as read"));
    }

    /**
     * Mark all property alerts as read for the authenticated tenant
     */
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAlertsAsRead(Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Marking all property alerts as read for tenant: {}", tenantId);

        propertyAlertService.markAllAlertsAsRead(tenantId);
        return ResponseEntity.ok(ApiResponse.success("All alerts marked as read"));
    }

    /**
     * Get the property details for a specific alert
     */
    @GetMapping("/{alertId}/property")
    public ResponseEntity<ApiResponse<Property>> getAlertProperty(
            @PathVariable Long alertId,
            Authentication authentication) {
        Long tenantId = getUserIdFromAuthentication(authentication);
        log.info("Getting property for alert {} for tenant: {}", alertId, tenantId);

        Property property = propertyAlertService.getAlertProperty(alertId, tenantId);
        return ResponseEntity.ok(ApiResponse.success("Property retrieved", property));
    }

    /**
     * Get user ID from authentication
     */
    private Long getUserIdFromAuthentication(Authentication authentication) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (requestAttributes != null) {
            Object userId = requestAttributes.getRequest().getAttribute("userId");
            if (userId instanceof Long longUserId) {
                return longUserId;
            }
            if (userId instanceof String stringUserId) {
                try {
                    return Long.parseLong(stringUserId);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid user ID in authentication");
        }
    }
}