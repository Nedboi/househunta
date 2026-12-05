package com.househunt.repository;

import com.househunt.model.entity.BlockedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for BlockedUser entity
 * Issue #14: Add blocked_users table and API
 */
@Repository
public interface BlockedUserRepository extends JpaRepository<BlockedUser, Long> {

    /**
     * Check if a user has blocked another user
     */
    Optional<BlockedUser> findByBlockerIdAndBlockedIdAndIsDeletedFalse(Long blockerId, Long blockedId);

    /**
     * Check if blocker has blocked a specific user
     */
    boolean existsByBlockerIdAndBlockedIdAndIsDeletedFalse(Long blockerId, Long blockedId);

    /**
     * Get all users blocked by a specific user
     */
    @Query("SELECT bu.blocked.id FROM BlockedUser bu WHERE bu.blocker.id = :blockerId AND bu.isDeleted = false")
    List<Long> findBlockedUserIdsByBlockerId(@Param("blockerId") Long blockerId);

    /**
     * Get all blocked user records for a blocker
     */
    List<BlockedUser> findByBlockerIdAndIsDeletedFalse(Long blockerId);

    /**
     * Get all users who have blocked a specific user
     */
    List<BlockedUser> findByBlockedIdAndIsDeletedFalse(Long blockedId);

    /**
     * Check if either user has blocked the other (mutual block check)
     */
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM BlockedUser b " +
            "WHERE ((b.blocker.id = :userId1 AND b.blocked.id = :userId2) " +
            "OR (b.blocker.id = :userId2 AND b.blocked.id = :userId1)) " +
            "AND b.isDeleted = false")
    boolean existsMutualBlock(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}