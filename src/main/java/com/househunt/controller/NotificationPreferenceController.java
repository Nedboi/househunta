package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.whatsapp.NotificationPreferenceDto;
import com.househunt.model.entity.User;
import com.househunt.model.entity.UserNotificationPreference;
import com.househunt.repository.UserNotificationPreferenceRepository;
import com.househunt.repository.UserRepository;
import com.househunt.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Per-user notification preferences.
 */
@RestController
@RequestMapping("/api/v1/notifications/preferences")
@RequiredArgsConstructor
public class NotificationPreferenceController {

    private final UserRepository userRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;

    @GetMapping
    public ApiResponse<NotificationPreferenceDto> get(Authentication auth) {
        Long userId = CurrentUser.id(auth);
        UserNotificationPreference p = preferenceRepository.findByUserId(userId).orElse(null);
        return ApiResponse.success(toDto(p));
    }

    @PutMapping
    public ApiResponse<NotificationPreferenceDto> update(@RequestBody NotificationPreferenceDto dto, Authentication auth) {
        Long userId = CurrentUser.id(auth);
        User user = userRepository.findById(userId).orElseThrow();
        UserNotificationPreference p = preferenceRepository.findByUserId(userId)
                .orElseGet(() -> UserNotificationPreference.builder().user(user).build());
        if (dto.getWhatsappEnabled() != null) p.setWhatsappEnabled(dto.getWhatsappEnabled());
        if (dto.getNewMatch() != null) p.setNewMatch(dto.getNewMatch());
        if (dto.getNewEnquiry() != null) p.setNewEnquiry(dto.getNewEnquiry());
        if (dto.getNewMessage() != null) p.setNewMessage(dto.getNewMessage());
        if (dto.getInspection() != null) p.setInspection(dto.getInspection());
        if (dto.getPropertyRecommendation() != null) p.setPropertyRecommendation(dto.getPropertyRecommendation());
        if (dto.getAccountSecurity() != null) p.setAccountSecurity(dto.getAccountSecurity());
        return ApiResponse.success(toDto(preferenceRepository.save(p)));
    }

    private NotificationPreferenceDto toDto(UserNotificationPreference p) {
        if (p == null)
            return NotificationPreferenceDto.builder()
                    .whatsappEnabled(true).newMatch(true).newEnquiry(true).newMessage(true)
                    .inspection(true).propertyRecommendation(false).accountSecurity(true).build();
        return NotificationPreferenceDto.builder()
                .whatsappEnabled(p.getWhatsappEnabled())
                .newMatch(p.getNewMatch())
                .newEnquiry(p.getNewEnquiry())
                .newMessage(p.getNewMessage())
                .inspection(p.getInspection())
                .propertyRecommendation(p.getPropertyRecommendation())
                .accountSecurity(p.getAccountSecurity())
                .build();
    }
}