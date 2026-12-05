package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.enums.PlanType;
import com.househunt.service.SubscriptionService;
import com.househunt.service.SubscriptionService.SubscriptionStatusResponse;
import com.househunt.service.SubscriptionService.SwipeLimitCheckResult;
import com.househunt.service.SubscriptionService.SwipeStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Subscription Controller
 * 
 * Handles subscription management and swipe limit enforcement.
 * Provides endpoints for subscription status, swipe limits, and plan
 * management.
 */
@RestController
@RequestMapping("/api/v1/subscription")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    /**
     * Get current subscription status for the authenticated user
     */
    @GetMapping("/status")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<SubscriptionStatusResponse>> getSubscriptionStatus(
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        log.info("Getting subscription status for user: {}", userId);

        SubscriptionStatusResponse status = subscriptionService.getSubscriptionStatus(userId);
        return ResponseEntity.ok(ApiResponse.success("Subscription status retrieved", status));
    }

    /**
     * Get swipe status including limit information
     */
    @GetMapping("/swipe-status")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<SwipeStatus>> getSwipeStatus(Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        log.info("Getting swipe status for user: {}", userId);

        SwipeStatus status = subscriptionService.getSwipeStatus(userId);
        return ResponseEntity.ok(ApiResponse.success("Swipe status retrieved", status));
    }

    /**
     * Check if user can perform a swipe (for UI blocking)
     */
    @GetMapping("/can-swipe")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> canSwipe(Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        log.info("Checking swipe limit for user: {}", userId);

        SwipeLimitCheckResult result = subscriptionService.checkSwipeLimit(userId);

        Map<String, Object> response = Map.of(
                "canSwipe", result.isCanSwipe(),
                "hasSubscription", result.isHasSubscription(),
                "remainingSwipes", result.getRemainingSwipes(),
                "freeSwipesUsed", result.getFreeSwipesUsed(),
                "message", result.getMessage());

        return ResponseEntity.ok(ApiResponse.success("Swipe limit checked", response));
    }

    /**
     * Subscribe to a plan
     */
    @PostMapping("/subscribe")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> subscribe(
            @RequestParam PlanType planType,
            @RequestParam(required = false) String paymentReference,
            @RequestParam(required = false) BigDecimal amountPaid,
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        log.info("User {} subscribing to plan: {}", userId, planType);

        try {
            var subscription = subscriptionService.subscribe(userId, planType, paymentReference,
                    amountPaid != null ? amountPaid : BigDecimal.ZERO);

            Map<String, Object> response = Map.of(
                    "subscriptionId", subscription.getId(),
                    "planType", subscription.getPlanType(),
                    "status", subscription.getStatus(),
                    "startDate", subscription.getStartDate(),
                    "endDate", subscription.getEndDate(),
                    "message", "Successfully subscribed to " + planType + " plan");

            return ResponseEntity.ok(ApiResponse.success("Subscription successful", response));
        } catch (Exception e) {
            log.error("Subscription failed for user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Subscription failed: " + e.getMessage()));
        }
    }

    /**
     * Cancel subscription
     */
    @PostMapping("/cancel")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<String>> cancelSubscription(
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        log.info("Cancelling subscription for user: {}", userId);

        try {
            subscriptionService.cancelSubscription(userId, reason != null ? reason : "User requested cancellation");
            return ResponseEntity.ok(ApiResponse.success("Subscription cancelled successfully"));
        } catch (Exception e) {
            log.error("Cancellation failed for user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Cancellation failed: " + e.getMessage()));
        }
    }

    /**
     * Get available subscription plans
     */
    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAvailablePlans() {

        Map<String, Object> plans = Map.of(
                "FREE", Map.of(
                        "planType", "FREE",
                        "name", "Free Plan",
                        "description", "7 free likes included",
                        "price", BigDecimal.ZERO,
                        "features", new String[] { "7_free_swipes", "basic_matching" }),
                "BASIC", Map.of(
                        "planType", "BASIC",
                        "name", "Basic Plan",
                        "description", "Unlimited swipes for 30 days",
                        "price", new BigDecimal("9.99"),
                        "features", new String[] { "unlimited_swipes", "priority_visibility" }),
                "PREMIUM", Map.of(
                        "planType", "PREMIUM",
                        "name", "Premium Plan",
                        "description", "Unlimited swipes with premium features",
                        "price", new BigDecimal("19.99"),
                        "features", new String[] { "unlimited_swipes", "priority_visibility",
                                "advanced_filters", "read_receipts" }));

        return ResponseEntity.ok(ApiResponse.success("Available plans retrieved", plans));
    }

    /**
     * Get swipe limit info (for UI display)
     */
    @GetMapping("/swipe-limit-info")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSwipeLimitInfo(Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        SwipeStatus status = subscriptionService.getSwipeStatus(userId);

        Map<String, Object> info = Map.of(
                "freeSwipesUsed", status.getFreeSwipesUsed(),
                "remainingFreeSwipes", status.getRemainingFreeSwipes(),
                "hasActiveSubscription", status.isHasActiveSubscription(),
                "canSwipeMore", status.isCanSwipeMore(),
                "totalSwipes", status.getTotalSwipes(),
                "positiveSwipes", status.getPositiveSwipes(),
                "negativeSwipes", status.getNegativeSwipes());

        return ResponseEntity.ok(ApiResponse.success("Swipe limit info retrieved", info));
    }

    /**
     * Extract user ID from authentication
     */
    private Long getUserIdFromAuthentication(Authentication authentication) {
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid user ID in authentication");
        }
    }
}