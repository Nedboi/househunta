package com.househunt.repository;

import com.househunt.model.entity.SwipeTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SwipeTrackingRepository extends JpaRepository<SwipeTracking, Long> {

    /**
     * Find swipe tracking by user ID
     */
    Optional<SwipeTracking> findByUserId(Long userId);

    /**
     * Check if user has reached free swipe limit
     */
    @Query("SELECT st.freeSwipesUsed >= :freeLimit FROM SwipeTracking st WHERE st.user.id = :userId")
    boolean hasReachedFreeLimit(@Param("userId") Long userId, @Param("freeLimit") int freeLimit);

    /**
     * Get remaining free swipes for user
     */
    @Query("SELECT :freeLimit - st.freeSwipesUsed FROM SwipeTracking st WHERE st.user.id = :userId")
    int getRemainingFreeSwipes(@Param("userId") Long userId, @Param("freeLimit") int freeLimit);

    /**
     * Increment positive swipes for user
     */
    @Modifying
    @Transactional
    @Query("UPDATE SwipeTracking st SET st.positiveSwipes = st.positiveSwipes + 1, st.totalSwipes = st.totalSwipes + 1, st.lastSwipeAt = CURRENT_TIMESTAMP WHERE st.user.id = :userId")
    int incrementPositiveSwipes(@Param("userId") Long userId);

    /**
     * Increment negative swipes for user
     */
    @Modifying
    @Transactional
    @Query("UPDATE SwipeTracking st SET st.negativeSwipes = st.negativeSwipes + 1, st.totalSwipes = st.totalSwipes + 1, st.lastSwipeAt = CURRENT_TIMESTAMP WHERE st.user.id = :userId")
    int incrementNegativeSwipes(@Param("userId") Long userId);

    /**
     * Increment free swipes used for user
     */
    @Modifying
    @Transactional
    @Query("UPDATE SwipeTracking st SET st.freeSwipesUsed = st.freeSwipesUsed + 1 WHERE st.user.id = :userId")
    int incrementFreeSwipesUsed(@Param("userId") Long userId);

    /**
     * Reset tracking for user
     */
    @Modifying
    @Transactional
    @Query("UPDATE SwipeTracking st SET st.positiveSwipes = 0, st.negativeSwipes = 0, st.totalSwipes = 0, st.freeSwipesUsed = 0, st.lastResetAt = CURRENT_TIMESTAMP WHERE st.user.id = :userId")
    int resetTracking(@Param("userId") Long userId);

    /**
     * Find users with high swipe activity (for analytics)
     */
    @Query("SELECT st FROM SwipeTracking st WHERE st.totalSwipes > :threshold ORDER BY st.totalSwipes DESC")
    List<SwipeTracking> findHighActivityUsers(@Param("threshold") int threshold);

    /**
     * Get total swipes in date range
     */
    @Query("SELECT SUM(st.totalSwipes) FROM SwipeTracking st WHERE st.lastSwipeAt BETWEEN :startDate AND :endDate")
    Long getTotalSwipesInDateRange(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    /**
     * Get average swipes per user
     */
    @Query("SELECT AVG(st.totalSwipes) FROM SwipeTracking st")
    Double getAverageSwipesPerUser();

    /**
     * Find users who haven't swiped in a while
     */
    @Query("SELECT st FROM SwipeTracking st WHERE st.lastSwipeAt IS NULL OR st.lastSwipeAt < :cutoffDate")
    List<SwipeTracking> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);
}