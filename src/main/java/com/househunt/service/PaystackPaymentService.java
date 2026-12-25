package com.househunt.service;

import com.househunt.model.entity.PaymentGatewayConfig;
import com.househunt.repository.PaymentGatewayConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Paystack payment gateway. Credentials are read from the encrypted
 * admin-managed configuration (provider = "paystack").
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaystackPaymentService {

    private final PaymentGatewayConfigRepository configRepository;
    private final com.househunt.service.ai.security.AesEncryptionService encryptionService;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BASE = "https://api.paystack.co";

    public boolean isConfigured() {
        return getSecretKey() != null;
    }

    private String getSecretKey() {
        PaymentGatewayConfig c = configRepository.findFirstByProviderOrderByIdDesc("paystack");
        if (c == null || c.getSecretKeyEncrypted() == null || c.getSecretKeyEncrypted().isBlank())
            return null;
        try {
            return encryptionService.decrypt(c.getSecretKeyEncrypted());
        } catch (Exception e) {
            log.error("Failed to decrypt Paystack secret key: {}", e.getMessage());
            return null;
        }
    }

    private HttpHeaders auth() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.setBearerAuth(getSecretKey());
        return h;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> initialize(String email, long amountKobo, String currency,
                                          String reference, String callbackUrl) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("amount", amountKobo);
        body.put("currency", currency);
        body.put("reference", reference);
        if (callbackUrl != null) body.put("callback_url", callbackUrl);
        ResponseEntity<Map<String, Object>> resp = (ResponseEntity<Map<String, Object>>) (ResponseEntity<?>) restTemplate.postForEntity(BASE + "/transaction/initialize",
                new HttpEntity<>(body, auth()), Map.class);
        return resp.getBody();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> verify(String reference) {
        ResponseEntity<Map<String, Object>> resp = (ResponseEntity<Map<String, Object>>) (ResponseEntity<?>) restTemplate.exchange(BASE + "/transaction/verify/" + reference,
                HttpMethod.GET, new HttpEntity<>(auth()), Map.class);
        return resp.getBody();
    }
}
