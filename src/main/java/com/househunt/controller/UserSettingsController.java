package com.househunt.controller;

import com.househunt.dto.WhatsAppPreferencesRequest;
import com.househunt.model.entity.User;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for user settings including WhatsApp preferences
 */
@RestController
@RequestMapping("/api/v1/settings")
@RequiredArgsConstructor
@Slf4j
public class UserSettingsController {

    private final UserRepository userRepository;

    /**
     * Get WhatsApp notification preferences for current user
     */
    @GetMapping("/whatsapp")
    public ResponseEntity<Map<String, Object>> getWhatsAppPreferences(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return ResponseEntity.ok(Map.of(
                "whatsappNumber", user.getWhatsappNumber() != null ? user.getWhatsappNumber() : "",
                "whatsappOptIn", user.getWhatsappOptIn() != null ? user.getWhatsappOptIn() : false));
    }

    /**
     * Update WhatsApp notification preferences
     */
    @PutMapping("/whatsapp")
    public ResponseEntity<Map<String, String>> updateWhatsAppPreferences(
            @RequestBody WhatsAppPreferencesRequest request,
            Authentication authentication) {

        Long userId = getUserIdFromAuthentication(authentication);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Validate phone number if provided
        if (request.getWhatsappNumber() != null && !request.getWhatsappNumber().isEmpty()) {
            String phone = request.getWhatsappNumber().replaceAll("\\D", "");
            if (phone.length() < 10) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid phone number"));
            }
            user.setWhatsappNumber(phone);
        }

        // Only allow opt-in if phone number is provided
        if (Boolean.TRUE.equals(request.getWhatsappOptIn()) &&
                (user.getWhatsappNumber() == null || user.getWhatsappNumber().isEmpty())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Phone number required for WhatsApp notifications"));
        }

        if (request.getWhatsappOptIn() != null) {
            user.setWhatsappOptIn(request.getWhatsappOptIn());
        }

        userRepository.save(user);

        log.info("Updated WhatsApp preferences for user: {}", userId);

        return ResponseEntity.ok(Map.of("message", "WhatsApp preferences updated successfully"));
    }

    private Long getUserIdFromAuthentication(Authentication authentication) {
        try {
            return Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid user ID in authentication");
        }
    }
}