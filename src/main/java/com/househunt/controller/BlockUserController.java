package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.BlockedUser;
import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import com.househunt.service.BlockUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller for user blocking functionality
 * Issue #14: Add blocked_users table and API
 */
@RestController
@RequestMapping("/api/v1/blocks")
@RequiredArgsConstructor
@Tag(name = "Block User API", description = "APIs for blocking and unblocking users")
public class BlockUserController {

    private final BlockUserService blockUserService;
    private final UserRepository userRepository;

    /**
     * Block a user
     */
    @PostMapping("/{userId}")
    @Operation(summary = "Block a user", description = "Block another user for safety")
    public ResponseEntity<ApiResponse<BlockedUser>> blockUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        Long currentUserId = getCurrentUserId(authentication);

        try {
            BlockedUser blockedUser = blockUserService.blockUser(currentUserId, userId, reason);
            return ResponseEntity.ok(ApiResponse.success("User blocked successfully", blockedUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }

    /**
     * Unblock a user
     */
    @DeleteMapping("/{userId}")
    @Operation(summary = "Unblock a user", description = "Unblock a previously blocked user")
    public ResponseEntity<ApiResponse<Void>> unblockUser(
            @PathVariable Long userId,
            Authentication authentication) {

        Long currentUserId = getCurrentUserId(authentication);

        boolean success = blockUserService.unblockUser(currentUserId, userId);
        if (success) {
            return ResponseEntity.ok(ApiResponse.success("User unblocked successfully", null));
        } else {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, "User was not blocked"));
        }
    }

    /**
     * Get all blocked users
     */
    @GetMapping
    @Operation(summary = "Get blocked users", description = "Get list of users you have blocked")
    public ResponseEntity<ApiResponse<List<BlockedUserInfo>>> getBlockedUsers(Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);

        List<BlockedUser> blockedUsers = blockUserService.getBlockedUsers(currentUserId);

        // Transform to include user details
        var blockedList = blockedUsers.stream()
                .map(bu -> {
                    User blocked = bu.getBlocked();
                    return new BlockedUserInfo(
                            bu.getId(),
                            blocked.getId(),
                            blocked.getEmail(),
                            bu.getReason(),
                            bu.getBlockedAt());
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Blocked users retrieved", blockedList));
    }

    /**
     * Check if a user is blocked
     */
    @GetMapping("/check/{userId}")
    @Operation(summary = "Check if user is blocked", description = "Check if a specific user is blocked")
    public ResponseEntity<ApiResponse<Boolean>> checkBlocked(
            @PathVariable Long userId,
            Authentication authentication) {

        Long currentUserId = getCurrentUserId(authentication);

        boolean isBlocked = blockUserService.isBlocked(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("Block status retrieved", isBlocked));
    }

    /**
     * Get count of blocked users
     */
    @GetMapping("/count")
    @Operation(summary = "Get blocked count", description = "Get count of blocked users")
    public ResponseEntity<ApiResponse<Long>> getBlockedCount(Authentication authentication) {
        Long currentUserId = getCurrentUserId(authentication);

        long count = blockUserService.getBlockedCount(currentUserId);
        return ResponseEntity.ok(ApiResponse.success("Blocked count retrieved", count));
    }

    /**
     * Get current user ID from authentication
     */
    private Long getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getId();
    }

    /**
     * DTO for blocked user info
     */
    private record BlockedUserInfo(
            Long blockId,
            Long userId,
            String email,
            String reason,
            java.time.LocalDateTime blockedAt) {
    }
}