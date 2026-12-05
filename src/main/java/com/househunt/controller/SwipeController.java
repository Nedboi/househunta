package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.swipe.BatchSwipeRequest;
import com.househunt.dto.swipe.BatchSwipeResponse;
import com.househunt.dto.swipe.BulkSwipeRequest;
import com.househunt.dto.swipe.BulkSwipeResult;
import com.househunt.dto.swipe.SwipeQueueResponse;
import com.househunt.exception.SwipeLimitExceededException;
import com.househunt.model.enums.SwipeDirection;
import com.househunt.service.SwipeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/swipe")
@RequiredArgsConstructor
@Slf4j
public class SwipeController {

    private final SwipeService swipeService;

    // ==================== LANDLORD SWIPE ENDPOINTS ====================

    /**
     * Get the swipe queue of tenants for a landlord
     * 
     * @param propertyId     (optional) - specific property to get tenants for
     * @param page           - page number (default: 1)
     * @param pageSize       - number of results per page (default: 20, max: 100)
     * @param authentication - the authenticated landlord
     * @return paginated list of tenant candidates ranked by preference matching
     */
    @GetMapping("/queue")
    public ResponseEntity<SwipeQueueResponse> getSwipeQueue(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {

        log.info("Getting swipe queue for landlord: {}, propertyId: {}, page: {}, pageSize: {}",
                authentication.getName(), propertyId, page, pageSize);

        // Get landlord ID from authentication
        Long landlordId = getLandlordIdFromAuthentication(authentication);

        // Validate pagination parameters
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 20;
        }

        SwipeQueueResponse response = swipeService.getSwipeQueue(landlordId, propertyId, page, pageSize);

        return ResponseEntity.ok(response);
    }

    /**
     * Record a swipe action (like or pass)
     * 
     * @param tenantId       - the tenant's user ID
     * @param propertyId     - the property ID
     * @param direction      - "RIGHT" for like, "LEFT" for pass
     * @param reason         (optional) - reason for the swipe
     * @param authentication - the authenticated landlord
     * @return confirmation of swipe action
     */
    @PostMapping("/action")
    public ResponseEntity<String> recordSwipe(
            @RequestParam Long tenantId,
            @RequestParam Long propertyId,
            @RequestParam String direction,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        Long landlordId = getLandlordIdFromAuthentication(authentication);

        log.info("Recording swipe: landlord={}, tenant={}, property={}, direction={}",
                landlordId, tenantId, propertyId, direction);

        SwipeDirection swipeDirection;
        try {
            swipeDirection = SwipeDirection.valueOf(direction.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid direction. Use LEFT or RIGHT.");
        }

        // SECURITY FIX: Verify property ownership before allowing swipe
        if (!swipeService.isPropertyOwnedByLandlord(propertyId, landlordId)) {
            return ResponseEntity.status(403).body("You do not have permission to swipe on this property");
        }

        boolean success = swipeService.recordSwipe(landlordId, tenantId, propertyId, swipeDirection, reason);

        if (success) {
            return ResponseEntity.ok("Swipe recorded successfully");
        } else {
            return ResponseEntity.badRequest().body("Duplicate swipe detected or invalid request");
        }
    }

    /**
     * Get matches for the landlord with pagination
     * 
     * @param page           - page number (default: 1)
     * @param pageSize       - number of results per page (default: 20, max: 100)
     * @param authentication - the authenticated landlord
     * @return paginated list of matches
     */
    @GetMapping("/matches")
    public ResponseEntity<?> getMatches(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {

        Long landlordId = getLandlordIdFromAuthentication(authentication);
        log.info("Getting matches for landlord: {}, page: {}, pageSize: {}", landlordId, page, pageSize);

        // Validate pagination parameters
        if (page < 1) {
            page = 1;
        }
        if (pageSize < 1) {
            pageSize = 20;
        }
        pageSize = Math.min(pageSize, 100);

        var response = swipeService.getActiveMatchesPaginated(landlordId, page, pageSize);
        return ResponseEntity.ok(response);
    }

    /**
     * Unmatch a previous match
     * 
     * @param tenantId       - the tenant's user ID
     * @param propertyId     - the property ID
     * @param authentication - the authenticated landlord
     * @return confirmation of unmatch
     */
    @DeleteMapping("/match")
    public ResponseEntity<String> unmatch(
            @RequestParam Long tenantId,
            @RequestParam Long propertyId,
            Authentication authentication) {

        Long landlordId = getLandlordIdFromAuthentication(authentication);

        log.info("Unmatching: landlord={}, tenant={}, property={}", landlordId, tenantId, propertyId);

        boolean success = swipeService.unmatch(landlordId, tenantId, propertyId);

        if (success) {
            return ResponseEntity.ok("Unmatched successfully");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Trigger a re-filter when landlord updates preferences
     * This invalidates the cache to ensure fresh results
     * 
     * @param authentication - the authenticated landlord
     * @return confirmation message
     */
    @PostMapping("/refilter")
    public ResponseEntity<String> triggerReFilter(Authentication authentication) {
        Long landlordId = getLandlordIdFromAuthentication(authentication);

        log.info("Triggering re-filter for landlord: {}", landlordId);

        swipeService.triggerReFilter(landlordId);

        return ResponseEntity
                .ok("Re-filter triggered. Cache invalidated. Next swipe queue request will use updated preferences.");
    }

    /**
     * Get count of matching tenants without fetching full data
     * 
     * @param propertyId     (optional) - specific property
     * @param authentication - the authenticated landlord
     * @return count of matching tenants
     */
    @GetMapping("/queue/count")
    public ResponseEntity<Long> getMatchingTenantCount(
            @RequestParam(required = false) Long propertyId,
            Authentication authentication) {

        Long landlordId = getLandlordIdFromAuthentication(authentication);

        log.info("Getting matching tenant count for landlord: {}, propertyId: {}", landlordId, propertyId);

        Long count = swipeService.getMatchingTenantCount(landlordId, propertyId);
        return ResponseEntity.ok(count);
    }

    /**
     * Clear cache for the landlord
     * 
     * @param authentication - the authenticated landlord
     * @return confirmation message
     */
    @DeleteMapping("/cache")
    public ResponseEntity<String> clearCache(Authentication authentication) {
        Long landlordId = getLandlordIdFromAuthentication(authentication);

        log.info("Clearing cache for landlord: {}", landlordId);

        swipeService.clearCache(landlordId);

        return ResponseEntity.ok("Cache cleared successfully");
    }

    // ==================== TENANT SWIPE ENDPOINTS ====================

    /**
     * Get the swipe queue of properties for a tenant
     * Tenant version - gets properties based on tenant's preferences
     * 
     * @param page           - page number (default: 1)
     * @param pageSize       - number of results per page (default: 20, max: 100)
     * @param authentication - the authenticated tenant
     * @return paginated list of property candidates
     */
    @GetMapping("/tenant/queue")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<SwipeQueueResponse> getTenantSwipeQueue(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {

        Long tenantId = getTenantIdFromAuthentication(authentication);
        log.info("Getting tenant swipe queue for tenant: {}, page: {}, pageSize: {}",
                tenantId, page, pageSize);

        // Validate pagination parameters
        if (page < 1)
            page = 1;
        if (pageSize < 1)
            pageSize = 20;
        pageSize = Math.min(pageSize, 100);

        SwipeQueueResponse response = swipeService.getTenantSwipeQueue(tenantId, page, pageSize);
        return ResponseEntity.ok(response);
    }

    /**
     * Record a tenant's swipe action on a property
     * 
     * @param propertyId     - the property ID
     * @param direction      - "RIGHT" for like, "LEFT" for pass
     * @param reason         (optional) - reason for the swipe
     * @param authentication - the authenticated tenant
     * @return confirmation of swipe action
     */
    @PostMapping("/tenant/action")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<String> recordTenantSwipe(
            @RequestParam Long propertyId,
            @RequestParam String direction,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        Long tenantId = getTenantIdFromAuthentication(authentication);

        log.info("Recording tenant swipe: tenant={}, property={}, direction={}",
                tenantId, propertyId, direction);

        SwipeDirection swipeDirection;
        try {
            swipeDirection = SwipeDirection.valueOf(direction.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid direction. Use LEFT or RIGHT.");
        }

        try {
            boolean success = swipeService.recordTenantSwipe(tenantId, propertyId, swipeDirection, reason);

            if (success) {
                return ResponseEntity.ok("Swipe recorded successfully");
            } else {
                return ResponseEntity.badRequest().body("Duplicate swipe detected or invalid request");
            }
        } catch (SwipeLimitExceededException e) {
            return ResponseEntity.status(402) // Payment Required
                    .body("SUBSCRIPTION_REQUIRED: " + e.getMessage());
        }
    }

    /**
     * Get matches for the tenant with pagination
     * 
     * @param page           - page number (default: 1)
     * @param pageSize       - number of results per page (default: 20, max: 100)
     * @param authentication - the authenticated tenant
     * @return paginated list of matches
     */
    @GetMapping("/tenant/matches")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<?> getTenantMatches(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize,
            Authentication authentication) {

        Long tenantId = getTenantIdFromAuthentication(authentication);
        log.info("Getting matches for tenant: {}, page: {}, pageSize: {}", tenantId, page, pageSize);

        // Validate pagination parameters
        if (page < 1)
            page = 1;
        if (pageSize < 1)
            pageSize = 20;
        pageSize = Math.min(pageSize, 100);

        var response = swipeService.getTenantMatchesPaginated(tenantId, page, pageSize);
        return ResponseEntity.ok(response);
    }

    /**
     * Get count of matching properties for the tenant
     * 
     * @param authentication - the authenticated tenant
     * @return count of matching properties
     */
    @GetMapping("/tenant/queue/count")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<Long> getMatchingPropertyCount(Authentication authentication) {
        Long tenantId = getTenantIdFromAuthentication(authentication);
        log.info("Getting matching property count for tenant: {}", tenantId);

        Long count = swipeService.getMatchingPropertyCount(tenantId);
        return ResponseEntity.ok(count);
    }

    /**
     * Extract tenant ID from authentication
     */
    private Long getTenantIdFromAuthentication(Authentication authentication) {
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid tenant ID in authentication");
        }
    }

    /**
     * Extract landlord ID from authentication
     * This assumes the authentication contains the user ID
     */
    private Long getLandlordIdFromAuthentication(Authentication authentication) {
        // In a real implementation, this would extract the user ID from the JWT token
        // For now, we assume it's the principal name as Long
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            // If it's not a number, we'd need to look up the user
            throw new IllegalStateException("Invalid landlord ID in authentication");
        }
    }

    // ==================== BULK SWIPE OPERATIONS ====================

    /**
     * Bulk swipe operations - swipe on multiple properties at once
     * POST /api/v1/swipe/bulk
     */
    @PostMapping("/bulk")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<List<BulkSwipeResult>>> bulkSwipe(
            @RequestBody BulkSwipeRequest request,
            Authentication authentication) {
        Long tenantId = getTenantIdFromAuthentication(authentication);
        log.info("Bulk swipe request from tenant: {} for {} properties", tenantId, request.getPropertyIds().size());

        List<BulkSwipeResult> results = swipeService.bulkSwipe(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success("Bulk swipe completed", results));
    }

    /**
     * Batch swipe on queue - swipe on next N properties in queue
     * POST /api/v1/swipe/batch
     */
    @PostMapping("/batch")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<BatchSwipeResponse>> batchSwipe(
            @RequestBody BatchSwipeRequest request,
            Authentication authentication) {
        Long tenantId = getTenantIdFromAuthentication(authentication);
        log.info("Batch swipe request from tenant: {} direction: {} count: {}",
                tenantId, request.getDirection(), request.getCount());

        BatchSwipeResponse response = swipeService.batchSwipe(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success("Batch swipe completed", response));
    }
}
