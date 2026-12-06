package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.WhatsAppNotification;
import com.househunt.repository.WhatsAppNotificationRepository;
import com.househunt.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * A user's own WhatsApp notification history. Users can never read another
 * user's history.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationHistoryController {

    private final WhatsAppNotificationRepository notificationRepository;

    @GetMapping
    public ApiResponse<List<WhatsAppNotification>> list(Authentication auth) {
        return ApiResponse.success(
                notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(CurrentUser.id(auth)));
    }

    @GetMapping("/{id}")
    public ApiResponse<WhatsAppNotification> get(@PathVariable Long id, Authentication auth) {
        Long userId = CurrentUser.id(auth);
        WhatsAppNotification n = notificationRepository.findById(id).orElseThrow(
                () -> new com.househunt.exception.ResourceNotFoundException("Notification not found"));
        if (!userId.equals(n.getRecipientUserId()))
            throw new com.househunt.exception.AccessDeniedException("You cannot view this notification");
        return ApiResponse.success(n);
    }
}