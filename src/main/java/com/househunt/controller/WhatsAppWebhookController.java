package com.househunt.controller;

import com.househunt.service.WhatsAppWebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * WhatsApp Business Cloud webhook (verification + inbound events).
 * Public: verification uses hub.verify_token; POSTs are validated by signature.
 */
@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookController {

    private final WhatsAppWebhookService webhookService;

    @GetMapping("/whatsapp")
    public ResponseEntity<String> verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        String result = webhookService.verify(mode, token, challenge);
        return result != null ? ResponseEntity.ok(result)
                : ResponseEntity.status(403).body("Verification failed");
    }

    @PostMapping("/whatsapp")
    public ResponseEntity<String> receive(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature) {
        try {
            webhookService.handle(payload, signature);
        } catch (Exception e) {
            log.error("Error handling WhatsApp webhook: {}", e.getMessage());
        }
        // Always 200 so Meta does not retry storm
        return ResponseEntity.ok("OK");
    }
}