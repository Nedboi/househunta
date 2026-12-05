package com.househunt.service;

import com.househunt.model.entity.BlockedUser;
import com.househunt.model.entity.User;
import com.househunt.repository.BlockedUserRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing blocked users
 * Issue #14: Add blocked_users table and API
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BlockUserService {

    private final BlockedUserRepository blockedUserRepository;
    private final UserRepository userRepository;

    /**
     * Block a user
     */
    @Transactional
    public BlockedUser blockUser(Long blockerId, Long blockedId, String reason) {
        log.info("Blocking user: blocker={}, blocked={}", blockerId, blockedId);

        // Cannot block yourself
        if (blockerId.equals(blockedId)) {
            throw new IllegalArgumentException("You cannot block yourself");
        }

        // Check if already blocked
        if (blockedUserRepository.existsByBlockerIdAndBlockedIdAndIsDeletedFalse(blockerId, blockedId)) {
            log.warn("User {} already blocked by {}", blockedId, blockerId);
            throw new IllegalArgumentException("User is already blocked");
        }

        // Validate users exist
        User blocker = userRepository.findById(blockerId)
                .orElseThrow(() -> new IllegalArgumentException("Blocker not found: " + blockerId));
        User blocked = userRepository.findById(blockedId)
                .orElseThrow(() -> new IllegalArgumentException("Blocked user not found: " + blockedId));

        BlockedUser blockedUser = BlockedUser.builder()
                .blocker(blocker)
                .blocked(blocked)
                .reason(reason)
                .blockedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        return blockedUserRepository.save(blockedUser);
    }

    /**
     * Unblock a user
     */
    @Transactional
    public boolean unblockUser(Long blockerId, Long blockedId) {
        log.info("Unblocking user: blocker={}, blocked={}", blockerId, blockedId);

        return blockedUserRepository.findByBlockerIdAndBlockedIdAndIsDeletedFalse(blockerId, blockedId)
                .map(blockedUser -> {
                    blockedUser.setIsDeleted(true);
                    blockedUser.setBlockedAt(LocalDateTime.now());
                    blockedUserRepository.save(blockedUser);
                    log.info("Successfully unblocked user {}", blockedId);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Get all blocked users for a specific user
     */
    public List<BlockedUser> getBlockedUsers(Long userId) {
        return blockedUserRepository.findByBlockerIdAndIsDeletedFalse(userId);
    }

    /**
     * Get IDs of all blocked users for a specific user (for filtering)
     */
    public List<Long> getBlockedUserIds(Long userId) {
        return blockedUserRepository.findBlockedUserIdsByBlockerId(userId);
    }

    /**
     * Check if a user has blocked another user
     */
    public boolean isBlocked(Long blockerId, Long blockedId) {
        return blockedUserRepository.existsByBlockerIdAndBlockedIdAndIsDeletedFalse(blockerId, blockedId);
    }

    /**
     * Check if either user has blocked the other (for mutual blocking scenarios)
     */
    public boolean hasAnyBlock(Long userId1, Long userId2) {
        return blockedUserRepository.existsMutualBlock(userId1, userId2);
    }

    /**
     * Get count of blocked users
     */
    public long getBlockedCount(Long userId) {
        return blockedUserRepository.findByBlockerIdAndIsDeletedFalse(userId).size();
    }
}