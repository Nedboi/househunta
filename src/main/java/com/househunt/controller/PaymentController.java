package com.househunt.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import com.househunt.service.FlutterwavePaymentService;
import com.househunt.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payment")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final FlutterwavePaymentService flutterwavePaymentService;
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    /**
     * Get available subscription packages for the user
     */
    @GetMapping("/packages")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAvailablePackages() {
        List<Map<String, Object>> packages = subscriptionService.getAvailablePackages();
        return ResponseEntity.ok(ApiResponse.success("Available packages retrieved", packages));
    }

    /**
     * Get current subscription status for the authenticated user
     */
    @GetMapping("/subscription-status")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSubscriptionStatus(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        var status = subscriptionService.getSubscriptionStatus(userId);

        Map<String, Object> response = Map.of(
                "hasSubscription", status.isHasSubscription(),
                "planType", status.getPlanType(),
                "status", status.getStatus(),
                "startDate", status.getStartDate(),
                "endDate", status.getEndDate(),
                "remainingDays", status.getRemainingDays(),
                "isActive", status.isActive()
        );

        return ResponseEntity.ok(ApiResponse.success("Subscription status retrieved", response));
    }

    /**
     * Get swipe status including limit information
     */
    @GetMapping("/swipe-status")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSwipeStatus(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        var status = subscriptionService.getSwipeStatus(userId);

        Map<String, Object> response = Map.of(
                "totalSwipes", status.getTotalSwipes(),
                "positiveSwipes", status.getPositiveSwipes(),
                "negativeSwipes", status.getNegativeSwipes(),
                "freeSwipesUsed", status.getFreeSwipesUsed(),
                "remainingFreeSwipes", status.getRemainingFreeSwipes(),
                "hasActiveSubscription", status.isHasActiveSubscription(),
                "canSwipeMore", status.isCanSwipeMore()
        );

        return ResponseEntity.ok(ApiResponse.success("Swipe status retrieved", response));
    }

    /**
     * Initialize a payment with Flutterwave
     */
    @PostMapping("/initialize")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> initializePayment(
            @RequestParam Long packageId,
            @RequestParam(required = false) String customerEmail,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String phoneNumber,
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);

        // Verify user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Map<String, Object> result = flutterwavePaymentService.initializePayment(
                userId, packageId,
                customerEmail != null ? customerEmail : user.getEmail(),
                customerName != null ? customerName : user.getEmail(),
                phoneNumber
        );

        boolean success = (Boolean) result.get("success");
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("Payment initialized successfully", result));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Payment initialization failed: " + result.get("message")));
        }
    }

    /**
     * Verify a payment with Flutterwave
     */
    @PostMapping("/verify")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyPayment(
            @RequestParam String txRef,
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);
        Map<String, Object> result = flutterwavePaymentService.verifyPayment(txRef);

        boolean success = (Boolean) result.get("success");
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("Payment verified successfully", result));
        } else {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(400, "Payment verification failed: " + result.get("message")));
        }
    }

    /**
     * Get payment transactions for the authenticated user
     */
    @GetMapping("/transactions")
    @PreAuthorize("hasRole('TENANT')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getUserTransactions(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        // We need access to transaction repository - let's use a simple approach
        // For now, return empty list; this can be enhanced later
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved", List.of()));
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

    /**
     * Flutterwave webhook endpoint (no authentication required)
     */
    @PostMapping("/flutterwave/webhook")
    public ResponseEntity<Map<String, Object>> flutterwaveWebhook(@RequestBody String payload) {
        try {
            JsonNode webhookData = objectMapper.readTree(payload);
            Map<String, Object> result = flutterwavePaymentService.handleWebhook(webhookData);
            boolean success = (Boolean) result.get("success");
            if (success) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
        } catch (Exception e) {
            log.error("Webhook processing error: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Webhook processing failed: " + e.getMessage()));
        }
    }
}
