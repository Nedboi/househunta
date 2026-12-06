package com.househunt.service;

import com.househunt.model.enums.WhatsAppNotificationType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Global (admin) enable/disable switches for notification event types.
 * Backed by Redis when available, with an in-memory fallback.
 */
@Service
@RequiredArgsConstructor
public class WhatsAppAdminSettingsService {

    private static final String DISABLED_KEY = "whatsapp:admin:disabled-events";
    private final StringRedisTemplate redisTemplate;

    private final Set<WhatsAppNotificationType> inMemoryDisabled = new HashSet<>();

    public boolean isEventEnabled(WhatsAppNotificationType type) {
        try {
            Set<String> disabled = redisTemplate.opsForSet().members(DISABLED_KEY);
            return disabled == null || !disabled.contains(type.name());
        } catch (Exception e) {
            return !inMemoryDisabled.contains(type);
        }
    }

    public void setEventEnabled(WhatsAppNotificationType type, boolean enabled) {
        try {
            if (enabled) {
                redisTemplate.opsForSet().remove(DISABLED_KEY, type.name());
            } else {
                redisTemplate.opsForSet().add(DISABLED_KEY, type.name());
            }
        } catch (Exception e) {
            if (enabled)
                inMemoryDisabled.remove(type);
            else
                inMemoryDisabled.add(type);
        }
    }

    public Set<WhatsAppNotificationType> disabledEvents() {
        try {
            Set<String> members = redisTemplate.opsForSet().members(DISABLED_KEY);
            if (members != null)
                return members.stream().map(WhatsAppNotificationType::valueOf).collect(Collectors.toSet());
        } catch (Exception ignored) {
        }
        return new HashSet<>(inMemoryDisabled);
    }
}