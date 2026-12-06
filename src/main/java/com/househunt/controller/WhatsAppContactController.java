package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.dto.whatsapp.WhatsAppRegisterRequest;
import com.househunt.dto.whatsapp.WhatsAppVerifyRequest;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.User;
import com.househunt.model.entity.WhatsAppContact;
import com.househunt.repository.UserNotificationPreferenceRepository;
import com.househunt.repository.UserRepository;
import com.househunt.repository.WhatsAppContactRepository;
import com.househunt.security.CurrentUser;
import com.househunt.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * WhatsApp contact registration, status, update and verification.
 */
@RestController
@RequestMapping("/api/v1/whatsapp")
@RequiredArgsConstructor
public class WhatsAppContactController {

    private final UserRepository userRepository;
    private final WhatsAppContactRepository contactRepository;
    private final UserNotificationPreferenceRepository preferenceRepository;
    private final WhatsAppService whatsAppService;
    private final StringRedisTemplate redisTemplate;

    @Value("${whatsapp.default-country-code:234}")
    private String defaultCountryCode;

    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@RequestBody WhatsAppRegisterRequest req, Authentication auth) {
        Long userId = CurrentUser.id(auth);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String normalized = normalize(req.getWhatsappNumber(), req.getCountryCode());
        user.setWhatsappNumber(normalized);
        user.setWhatsappOptIn(Boolean.TRUE.equals(req.getConsent()));
        user.setWhatsappOptOut(false);
        userRepository.save(user);

        WhatsAppContact contact = contactRepository.findByUserId(userId)
                .orElseGet(() -> WhatsAppContact.builder().user(user).build());
        contact.setWhatsappNumber(normalized);
        contact.setWhatsappNotificationsEnabled(true);
        contact.setWhatsappConsentStatus(Boolean.TRUE.equals(req.getConsent()) ? "GRANTED" : "PENDING");
        contact.setWhatsappConsentDate(LocalDateTime.now());
        if (req.getPreferredNotificationChannel() != null)
            contact.setPreferredNotificationChannel(req.getPreferredNotificationChannel());
        contactRepository.save(contact);

        Map<String, Object> out = new HashMap<>();
        out.put("whatsappNumber", normalized);
        out.put("verified", contact.getWhatsappVerified());
        out.put("consent", contact.getWhatsappConsentStatus());
        return ApiResponse.success(out);
    }

    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> status(Authentication auth) {
        Long userId = CurrentUser.id(auth);
        Optional<WhatsAppContact> contact = contactRepository.findByUserId(userId);
        Map<String, Object> out = new HashMap<>();
        out.put("registered", contact.isPresent());
        contact.ifPresent(c -> {
            out.put("whatsappNumber", c.getWhatsappNumber());
            out.put("verified", c.getWhatsappVerified());
            out.put("notificationsEnabled", c.getWhatsappNotificationsEnabled());
            out.put("consentStatus", c.getWhatsappConsentStatus());
            out.put("preferredChannel", c.getPreferredNotificationChannel());
        });
        return ApiResponse.success(out);
    }

    @PutMapping("/contact")
    public ApiResponse<Map<String, Object>> update(@RequestBody WhatsAppRegisterRequest req, Authentication auth) {
        return register(req, auth);
    }

    @PostMapping("/verify")
    public ApiResponse<Map<String, Object>> verify(@RequestBody WhatsAppVerifyRequest req, Authentication auth) {
        Long userId = CurrentUser.id(auth);
        String key = "whatsapp:verify:" + userId;
        String expected = redisTemplate.opsForValue().get(key);
        if (expected == null || !expected.equals(req.getCode())) {
            return ApiResponse.success(Map.of("verified", false, "message", "Invalid or expired code"));
        }
        redisTemplate.delete(key);
        WhatsAppContact contact = contactRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("WhatsApp contact not registered"));
        contact.setWhatsappVerified(true);
        contact.setWhatsappConsentStatus("GRANTED");
        contactRepository.save(contact);
        return ApiResponse.success(Map.of("verified", true));
    }

    /** Generate + send a verification code (called by the verify workflow). */
    @PostMapping("/verify/send")
    public ApiResponse<Map<String, Object>> sendCode(Authentication auth) {
        Long userId = CurrentUser.id(auth);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getWhatsappNumber() == null)
            return ApiResponse.success(Map.of("sent", false, "message", "No WhatsApp number registered"));

        String code = String.valueOf((int) (Math.random() * 900000) + 100000);
        redisTemplate.opsForValue().set("whatsapp:verify:" + userId, code, 10, TimeUnit.MINUTES);
        boolean sent = whatsAppService.sendMessageToPhone(user.getWhatsappNumber(),
                "Your HouseHunta verification code is " + code + ". It expires in 10 minutes.");
        return ApiResponse.success(Map.of("sent", sent));
    }

    private String normalize(String raw, String countryCode) {
        if (raw == null || raw.isBlank())
            throw new IllegalArgumentException("WhatsApp number is required");
        String digits = raw.replaceAll("[^\\d]", "");
        String cc = (countryCode != null && !countryCode.isBlank()) ? countryCode.replaceAll("[^\\d]", "")
                : defaultCountryCode;
        if (digits.startsWith("0"))
            digits = cc + digits.substring(1);
        else if (!digits.startsWith(cc))
            digits = cc + digits;
        if (digits.length() < 10 || digits.length() > 15)
            throw new IllegalArgumentException("Invalid phone number");
        return digits;
    }
}