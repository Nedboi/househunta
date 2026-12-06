package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.WhatsAppWebhookEvent;
import com.househunt.repository.WhatsAppWebhookEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles WhatsApp webhook verification, signature checking, de-duplication and
 * delivery-status synchronisation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookService {

    private final WhatsAppService whatsAppService;
    private final WhatsAppNotificationService notificationService;
    private final WhatsAppWebhookEventRepository webhookEventRepository;
    private final ObjectMapper objectMapper;

    @Value("${whatsapp.app.secret:}")
    private String appSecret;

    public String verify(String mode, String token, String challenge) {
        String expected = whatsAppService.getVerifyToken();
        if ("subscribe".equals(mode) && expected != null && expected.equals(token)) {
            log.info("WhatsApp webhook verified");
            return challenge;
        }
        log.warn("WhatsApp webhook verification failed");
        return null;
    }

    /**
     * Process an inbound webhook payload idempotently.
     */
    public void handle(Map<String, Object> payload, String signature) {
        if (!signatureValid(payload, signature)) {
            log.warn("Rejected WhatsApp webhook with invalid signature");
            return;
        }

        String eventId = extractEventId(payload);
        if (eventId != null && webhookEventRepository.existsByEventId(eventId)) {
            log.debug("Duplicate webhook event ignored: {}", eventId);
            return;
        }

        if (eventId != null) {
            try {
                webhookEventRepository.save(WhatsAppWebhookEvent.builder()
                        .eventId(eventId)
                        .eventType(extractEventType(payload))
                        .payload(objectMapper.writeValueAsString(payload))
                        .processed(true)
                        .build());
            } catch (Exception e) {
                log.debug("Could not persist webhook event: {}", e.getMessage());
            }
        }

        // Existing processing (updates NotificationLog, handles opt-in/out)
        whatsAppService.processWebhookPayload(payload);

        // Sync delivery status onto WhatsAppNotification rows
        syncDeliveryStatuses(payload);
    }

    @SuppressWarnings("unchecked")
    private void syncDeliveryStatuses(Map<String, Object> payload) {
        try {
            if (!payload.containsKey("entry"))
                return;
            for (Map<String, Object> entry : (List<Map<String, Object>>) payload.get("entry")) {
                if (!entry.containsKey("changes"))
                    continue;
                for (Map<String, Object> change : (List<Map<String, Object>>) entry.get("changes")) {
                    if (!change.containsKey("value"))
                        continue;
                    Map<String, Object> value = (Map<String, Object>) change.get("value");
                    if (value.containsKey("statuses")) {
                        for (Map<String, Object> status : (List<Map<String, Object>>) value.get("statuses")) {
                            String id = (String) status.get("id");
                            String state = (String) status.get("status");
                            notificationService.applyDeliveryStatus(id, state);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error syncing delivery statuses: {}", e.getMessage());
        }
    }

    private boolean signatureValid(Map<String, Object> payload, String signature) {
        if (appSecret == null || appSecret.isBlank())
            return true; // signature verification not configured
        if (signature == null || !signature.startsWith("sha256="))
            return false;
        try {
            String body = objectMapper.writeValueAsString(payload);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash)
                sb.append(String.format("%02x", b));
            return ("sha256=" + sb.toString()).equals(signature);
        } catch (Exception e) {
            log.error("Signature verification error: {}", e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private String extractEventId(Map<String, Object> payload) {
        try {
            if (!payload.containsKey("entry"))
                return null;
            for (Map<String, Object> entry : (List<Map<String, Object>>) payload.get("entry")) {
                if (entry.containsKey("id"))
                    return "entry:" + entry.get("id");
            }
        } catch (Exception ignored) {
        }
        return "evt:" + UUID.randomUUID();
    }

    @SuppressWarnings("unchecked")
    private String extractEventType(Map<String, Object> payload) {
        try {
            for (Map<String, Object> entry : (List<Map<String, Object>>) payload.get("entry")) {
                for (Map<String, Object> change : (List<Map<String, Object>>) entry.get("changes")) {
                    if (change.containsKey("field"))
                        return (String) change.get("field");
                }
            }
        } catch (Exception ignored) {
        }
        return "unknown";
    }
}