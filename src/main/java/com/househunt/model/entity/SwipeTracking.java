package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "swipe_tracking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SwipeTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "total_swipes")
    @Builder.Default
    private Integer totalSwipes = 0;

    @Column(name = "positive_swipes")
    @Builder.Default
    private Integer positiveSwipes = 0;

    @Column(name = "negative_swipes")
    @Builder.Default
    private Integer negativeSwipes = 0;

    @Column(name = "last_swipe_at")
    private LocalDateTime lastSwipeAt;

    @Column(name = "last_reset_at")
    private LocalDateTime lastResetAt;

    @Column(name = "free_swipes_used")
    @Builder.Default
    private Integer freeSwipesUsed = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Check if user has reached free swipe limit
     */
    public boolean hasReachedFreeLimit(int freeLimit) {
        return freeSwipesUsed >= freeLimit;
    }

    /**
     * Get remaining free swipes
     */
    public int getRemainingFreeSwipes(int freeLimit) {
        return Math.max(0, freeLimit - freeSwipesUsed);
    }

    /**
     * Increment positive swipe count
     */
    public void incrementPositiveSwipe() {
        this.positiveSwipes++;
        this.totalSwipes++;
        this.lastSwipeAt = LocalDateTime.now();
    }

    /**
     * Increment negative swipe count
     */
    public void incrementNegativeSwipe() {
        this.negativeSwipes++;
        this.totalSwipes++;
        this.lastSwipeAt = LocalDateTime.now();
    }

    /**
     * Increment free swipes used
     */
    public void incrementFreeSwipesUsed() {
        this.freeSwipesUsed++;
    }

    /**
     * Reset tracking (for monthly reset if needed)
     */
    public void resetTracking() {
        this.positiveSwipes = 0;
        this.negativeSwipes = 0;
        this.totalSwipes = 0;
        this.freeSwipesUsed = 0;
        this.lastResetAt = LocalDateTime.now();
    }
}