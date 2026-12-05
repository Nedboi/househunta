package com.househunt.controller;

import com.househunt.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Webhook Controller for external service integrations
 * Handles WhatsApp delivery status updates and other webhooks
 */
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WhatsAppService whatsAppService;

    /**
     * WhatsApp webhook verification endpoint
     * GET /api/v1/webhooks/whatsapp
     */
    @GetMapping("/whatsapp")
    public ResponseEntity<String> verifyWhatsAppWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        log.info("WhatsApp webhook verification request: mode={}, token={}", mode, token);

        // Verify the token matches our configured token
        String verifyToken = whatsAppService.getVerifyToken();

        if ("subscribe".equals(mode) && verifyToken.equals(token)) {
            log.info("WhatsApp webhook verified successfully");
            return ResponseEntity.ok(challenge);
        } else {
            log.warn("WhatsApp webhook verification failed: invalid token");
            return ResponseEntity.status(403).body("Verification failed");
        }
    }

    /**
     * WhatsApp webhook for delivery status updates
     * POST /api/v1/webhooks/whatsapp
     */
    @PostMapping("/whatsapp")
    public ResponseEntity<String> handleWhatsAppWebhook(@RequestBody Map<String, Object> payload) {
        log.info("Received WhatsApp webhook: {}", payload);

        try {
            // Process the webhook payload
            whatsAppService.processWebhookPayload(payload);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook: {}", e.getMessage(), e);
            // Return 200 to prevent WhatsApp from retrying
            return ResponseEntity.ok("OK");
        }
    }

    /**
     * Health check endpoint for webhooks
     * GET /api/v1/webhooks/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "healthy",
                "service", "webhooks",
                "timestamp", java.time.LocalDateTime.now().toString()));
    }
}