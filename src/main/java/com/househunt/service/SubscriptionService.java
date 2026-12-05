package com.househunt.service;

import com.househunt.model.entity.Subscription;
import com.househunt.model.entity.SubscriptionPackage;
import com.househunt.model.entity.SwipeLimitConfig;
import com.househunt.model.entity.SwipeTracking;
import com.househunt.model.entity.User;
import com.househunt.model.enums.PlanType;
import com.househunt.model.enums.SubscriptionStatus;
import com.househunt.repository.SubscriptionPackageRepository;
import com.househunt.repository.SubscriptionRepository;
import com.househunt.repository.SwipeLimitConfigRepository;
import com.househunt.repository.SwipeTrackingRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Subscription Service
 * 
 * Handles subscription management and swipe limit enforcement.
 * Core business logic for the monetization layer.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SwipeTrackingRepository swipeTrackingRepository;
    private final UserRepository userRepository;
    private final SwipeLimitConfigRepository swipeLimitConfigRepository;
    private final SubscriptionPackageRepository subscriptionPackageRepository;

    private static final int BASIC_PLAN_DURATION_DAYS = 30;
    private static final int PREMIUM_PLAN_DURATION_DAYS = 30;

    /**
     * Get the configurable free swipe limit from admin settings, defaults to 7
     */
    private int getFreeSwipeLimit() {
        return swipeLimitConfigRepository.findByConfigKeyAndIsActiveTrue("free_swipe_limit")
                .map(SwipeLimitConfig::getConfigValue)
                .orElse(7);
    }

    /**
     * Check if user can perform a positive swipe (like)
     * This is the core enforcement logic
     */
    public SwipeLimitCheckResult checkSwipeLimit(Long userId) {
        log.info("Checking swipe limit for user: {}", userId);

        // Check if user has active subscription
        if (hasActiveSubscription(userId)) {
            log.info("User {} has active subscription - unlimited swipes", userId);
            return SwipeLimitCheckResult.builder()
                    .canSwipe(true)
                    .hasSubscription(true)
                    .remainingSwipes(-1) // Unlimited
                    .message("Unlimited swipes with subscription")
                    .build();
        }

        // Get or create swipe tracking
        SwipeTracking tracking = getOrCreateSwipeTracking(userId);

        // Check if free limit reached
        if (tracking.hasReachedFreeLimit(getFreeSwipeLimit())) {
            log.info("User {} has reached free swipe limit: {}/{}", userId, tracking.getFreeSwipesUsed(),
                    getFreeSwipeLimit());
            return SwipeLimitCheckResult.builder()
                    .canSwipe(false)
                    .hasSubscription(false)
                    .remainingSwipes(0)
                    .freeSwipesUsed(tracking.getFreeSwipesUsed())
                    .message("Free swipe limit reached. Subscribe to continue.")
                    .build();
        }

        int remaining = tracking.getRemainingFreeSwipes(getFreeSwipeLimit());
        log.info("User {} can swipe - remaining free swipes: {}", userId, remaining);

        return SwipeLimitCheckResult.builder()
                .canSwipe(true)
                .hasSubscription(false)
                .remainingSwipes(remaining)
                .freeSwipesUsed(tracking.getFreeSwipesUsed())
                .build();
    }

    /**
     * Check if user has active subscription
     */
    public boolean hasActiveSubscription(Long userId) {
        return subscriptionRepository.hasActiveSubscription(userId);
    }

    /**
     * Get user's active subscription
     */
    public Optional<Subscription> getActiveSubscription(Long userId) {
        return subscriptionRepository.findActiveSubscriptionByUserId(userId);
    }

    /**
     * Get or create swipe tracking for user
     */
    @Transactional
    public SwipeTracking getOrCreateSwipeTracking(Long userId) {
        return swipeTrackingRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

                    SwipeTracking newTracking = SwipeTracking.builder()
                            .user(user)
                            .totalSwipes(0)
                            .positiveSwipes(0)
                            .negativeSwipes(0)
                            .freeSwipesUsed(0)
                            .build();

                    return swipeTrackingRepository.save(newTracking);
                });
    }

    /**
     * Record a positive swipe (like) - increments free swipes used if no
     * subscription
     */
    @Transactional
    public void recordPositiveSwipe(Long userId) {
        log.info("Recording positive swipe for user: {}", userId);

        SwipeTracking tracking = getOrCreateSwipeTracking(userId);
        tracking.incrementPositiveSwipe();

        // Only increment free swipes used if no active subscription
        if (!hasActiveSubscription(userId)) {
            tracking.incrementFreeSwipesUsed();
            log.info("User {} free swipes used: {}/{}", userId, tracking.getFreeSwipesUsed(), getFreeSwipeLimit());
        }

        swipeTrackingRepository.save(tracking);
    }

    /**
     * Record a negative swipe (pass) - doesn't count against free limit
     */
    @Transactional
    public void recordNegativeSwipe(Long userId) {
        log.info("Recording negative swipe for user: {}", userId);

        SwipeTracking tracking = getOrCreateSwipeTracking(userId);
        tracking.incrementNegativeSwipe();
        swipeTrackingRepository.save(tracking);
    }

    /**
     * Subscribe user to a plan
     */
    @Transactional
    public Subscription subscribe(Long userId, PlanType planType, String paymentReference, BigDecimal amountPaid) {
        log.info("Subscribing user {} to plan: {}", userId, planType);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Cancel any existing active subscription
        cancelExistingSubscriptions(userId);

        // Calculate end date using default duration for plan type
        LocalDateTime startDate = LocalDateTime.now();
        LocalDateTime endDate = calculateEndDate(planType, startDate);

        // Create subscription
        Subscription subscription = Subscription.builder()
                .user(user)
                .planType(planType)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .paymentReference(paymentReference)
                .amountPaid(amountPaid)
                .currency("USD")
                .autoRenew(false)
                .build();

        Subscription savedSubscription = subscriptionRepository.save(subscription);

        log.info("User {} successfully subscribed to {} plan until {}", userId, planType, endDate);

        return savedSubscription;
    }

    /**
     * Subscribe user to a subscription package with custom duration and price
     */
    @Transactional
    public Subscription subscribe(Long userId, SubscriptionPackage pkg, String paymentReference, BigDecimal amountPaid) {
        log.info("Subscribing user {} to package: {}", userId, pkg.getName());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Cancel any existing active subscription
        cancelExistingSubscriptions(userId);

        // Calculate end date using package duration
        LocalDateTime startDate = LocalDateTime.now();
        LocalDateTime endDate = calculateEndDate(pkg.getDurationDays(), startDate);

        // Create subscription
        Subscription subscription = Subscription.builder()
                .user(user)
                .planType(pkg.getPlanType())
                .status(SubscriptionStatus.ACTIVE)
                .startDate(startDate)
                .endDate(endDate)
                .paymentReference(paymentReference)
                .amountPaid(amountPaid != null ? amountPaid : pkg.getPrice())
                .currency(pkg.getCurrency() != null ? pkg.getCurrency() : "USD")
                .autoRenew(false)
                .build();

        Subscription savedSubscription = subscriptionRepository.save(subscription);

        log.info("User {} successfully subscribed to package {} until {}", userId, pkg.getName(), endDate);

        return savedSubscription;
    }

    /**
     * Subscribe user to free plan (for new users)
     */
    @Transactional
    public Subscription initializeFreeSubscription(Long userId) {
        log.info("Initializing free subscription for user: {}", userId);

        // Check if user already has a subscription
        Optional<Subscription> existing = subscriptionRepository.findActiveSubscriptionByUserId(userId);
        if (existing.isPresent()) {
            log.info("User {} already has active subscription", userId);
            return existing.get();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Subscription freeSubscription = Subscription.builder()
                .user(user)
                .planType(PlanType.FREE)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDateTime.now())
                .endDate(LocalDateTime.now().plusDays(365)) // Free plan lasts 1 year
                .amountPaid(BigDecimal.ZERO)
                .currency("USD")
                .autoRenew(false)
                .build();

        return subscriptionRepository.save(freeSubscription);
    }

    /**
     * Cancel subscription
     */
    @Transactional
    public void cancelSubscription(Long userId, String reason) {
        log.info("Cancelling subscription for user: {}", userId);

        Optional<Subscription> activeSubscription = subscriptionRepository.findActiveSubscriptionByUserId(userId);

        if (activeSubscription.isPresent()) {
            Subscription subscription = activeSubscription.get();
            subscription.setStatus(SubscriptionStatus.CANCELLED);
            subscription.setCancelledAt(LocalDateTime.now());
            subscription.setCancellationReason(reason);
            subscriptionRepository.save(subscription);

            log.info("Subscription cancelled for user: {}", userId);
        }
    }

    /**
     * Cancel existing active subscriptions for a user
     */
    private void cancelExistingSubscriptions(Long userId) {
        List<Subscription> activeSubscriptions = subscriptionRepository
                .findByUserIdAndStatusIn(userId, List.of(SubscriptionStatus.ACTIVE, SubscriptionStatus.PENDING));

        for (Subscription subscription : activeSubscriptions) {
            subscription.setStatus(SubscriptionStatus.CANCELLED);
            subscription.setCancelledAt(LocalDateTime.now());
            subscription.setCancellationReason("Replaced by new subscription");
            subscriptionRepository.save(subscription);
        }
    }

    /**
     * Calculate subscription end date based on plan type
     */
    private LocalDateTime calculateEndDate(PlanType planType, LocalDateTime startDate) {
        int durationDays = switch (planType) {
            case BASIC -> BASIC_PLAN_DURATION_DAYS;
            case PREMIUM -> PREMIUM_PLAN_DURATION_DAYS;
            case FREE -> 365;
        };
        return startDate.plusDays(durationDays);
    }

    /**
     * Calculate subscription end date based on duration days
     */
    private LocalDateTime calculateEndDate(int durationDays, LocalDateTime startDate) {
        return startDate.plusDays(durationDays);
    }

    /**
     * Get available subscription packages from the database
     */
    public List<Map<String, Object>> getAvailablePackages() {
        List<SubscriptionPackage> packages = subscriptionPackageRepository.findByIsActiveTrueOrderBySortOrderAsc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SubscriptionPackage pkg : packages) {
            Map<String, Object> pkgMap = new HashMap<>();
            pkgMap.put("id", pkg.getId());
            pkgMap.put("planType", pkg.getPlanType());
            pkgMap.put("name", pkg.getName());
            pkgMap.put("description", pkg.getDescription());
            pkgMap.put("price", pkg.getPrice());
            pkgMap.put("currency", pkg.getCurrency());
            pkgMap.put("durationDays", pkg.getDurationDays());
            pkgMap.put("swipeLimit", pkg.getSwipeLimit());
            pkgMap.put("isUnlimitedSwipes", pkg.isUnlimitedSwipes());
            pkgMap.put("features", pkg.getFeaturesJson() != null ? pkg.getFeaturesJson() : "[]");
            pkgMap.put("isDefault", pkg.getIsDefault());
            result.add(pkgMap);
        }
        return result;
    }

    /**
     * Get swipe status for user
     */
    public SwipeStatus getSwipeStatus(Long userId) {
        SwipeTracking tracking = getOrCreateSwipeTracking(userId);
        boolean hasSubscription = hasActiveSubscription(userId);

        return SwipeStatus.builder()
                .totalSwipes(tracking.getTotalSwipes())
                .positiveSwipes(tracking.getPositiveSwipes())
                .negativeSwipes(tracking.getNegativeSwipes())
                .freeSwipesUsed(tracking.getFreeSwipesUsed())
                .remainingFreeSwipes(hasSubscription ? -1 : tracking.getRemainingFreeSwipes(getFreeSwipeLimit()))
                .hasActiveSubscription(hasSubscription)
                .canSwipeMore(hasSubscription || !tracking.hasReachedFreeLimit(getFreeSwipeLimit()))
                .build();
    }

    /**
     * Get subscription status for user
     */
    public SubscriptionStatusResponse getSubscriptionStatus(Long userId) {
        Optional<Subscription> activeSubscription = subscriptionRepository.findActiveSubscriptionByUserId(userId);

        if (activeSubscription.isPresent()) {
            Subscription subscription = activeSubscription.get();
            return SubscriptionStatusResponse.builder()
                    .hasSubscription(true)
                    .planType(subscription.getPlanType())
                    .status(subscription.getStatus())
                    .startDate(subscription.getStartDate())
                    .endDate(subscription.getEndDate())
                    .remainingDays(subscription.getRemainingDays())
                    .isActive(subscription.isActive())
                    .build();
        }

        return SubscriptionStatusResponse.builder()
                .hasSubscription(false)
                .planType(PlanType.FREE)
                .isActive(false)
                .build();
    }

    // ==================== INNER CLASSES ====================

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SwipeLimitCheckResult {
        private boolean canSwipe;
        private boolean hasSubscription;
        private int remainingSwipes;
        private int freeSwipesUsed;
        private String message;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SwipeStatus {
        private int totalSwipes;
        private int positiveSwipes;
        private int negativeSwipes;
        private int freeSwipesUsed;
        private int remainingFreeSwipes;
        private boolean hasActiveSubscription;
        private boolean canSwipeMore;
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class SubscriptionStatusResponse {
        private boolean hasSubscription;
        private PlanType planType;
        private SubscriptionStatus status;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private long remainingDays;
        private boolean isActive;
    }
}