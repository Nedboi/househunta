package com.househunt.repository;

import com.househunt.model.entity.Subscription;
import com.househunt.model.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    /**
     * Find active subscription for a user
     */
    Optional<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    /**
     * Find all active subscriptions for a user
     */
    List<Subscription> findByUserIdAndStatusIn(Long userId, List<SubscriptionStatus> statuses);

    /**
     * Find the most recent active subscription for a user
     */
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.status = 'ACTIVE' ORDER BY s.createdAt DESC")
    Optional<Subscription> findActiveSubscriptionByUserId(@Param("userId") Long userId);

    /**
     * Check if user has active subscription
     */
    @Query("SELECT COUNT(s) > 0 FROM Subscription s WHERE s.user.id = :userId AND s.status = 'ACTIVE' AND (s.endDate IS NULL OR s.endDate > CURRENT_TIMESTAMP)")
    boolean hasActiveSubscription(@Param("userId") Long userId);

    /**
     * Find expired subscriptions that need cleanup
     */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' AND s.endDate IS NOT NULL AND s.endDate < :cutoffDate")
    List<Subscription> findExpiredSubscriptions(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find subscriptions expiring soon
     */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' AND s.endDate IS NOT NULL AND s.endDate BETWEEN :startDate AND :endDate")
    List<Subscription> findSubscriptionsExpiringSoon(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Count active subscriptions
     */
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.status = 'ACTIVE'")
    long countActiveSubscriptions();

    /**
     * Find subscriptions by plan type
     */
    List<Subscription> findByPlanTypeAndStatus(String planType, SubscriptionStatus status);
}