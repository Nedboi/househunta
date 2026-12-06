package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.SocialAccountConnection;
import com.househunt.model.enums.SocialAccountStatus;
import com.househunt.model.enums.SocialPlatform;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * Authorised provider adapters. Real API calls are made only when a valid
 * access token exists; otherwise the adapter reports REQUIRES_AUTHORISATION.
 * No fabricated records are ever returned.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SocialProviderAdapterService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final com.househunt.service.ai.security.AesEncryptionService encryptionService;

    @Value("${whatsapp.api.version:v18.0}")
    private String graphVersion;

    @Value("${acquisition.tiktok.adapter-enabled:false}")
    private boolean tiktokAdapterEnabled;

    public static class AdapterResult {
        public final List<Map<String, Object>> records;
        public final boolean requiresAuthorisation;
        public final String message;
        public AdapterResult(List<Map<String, Object>> records, boolean requiresAuthorisation, String message) {
            this.records = records; this.requiresAuthorisation = requiresAuthorisation; this.message = message;
        }
        public static AdapterResult requires(String msg) { return new AdapterResult(List.of(), true, msg); }
        public static AdapterResult ok(List<Map<String, Object>> r) { return new AdapterResult(r, false, "ok"); }
    }

    public AdapterResult fetchComments(SocialAccountConnection c, String url) {
        if (c == null || !hasText(decrypt(c.getAccessTokenEncrypted())))
            return AdapterResult.requires("No valid access token. Connect an authorised account first.");
        try {
            return switch (c.getProvider()) {
                case FACEBOOK, INSTAGRAM -> graphComments(c, url);
                case TIKTOK -> tiktokAdapterEnabled
                        ? AdapterResult.requires("TikTok comment access requires an approved method; no authorised adapter configured.")
                        : AdapterResult.requires("TikTok adapter disabled. Enable only with an approved collection method.");
                default -> AdapterResult.requires("No authorised adapter for this provider.");
            };
        } catch (Exception e) {
            log.error("Adapter error for {}: {}", c.getProvider(), e.getMessage());
            return new AdapterResult(List.of(), false, "Adapter failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private AdapterResult graphComments(SocialAccountConnection c, String url) {
        String objectId = extractObjectId(url);
        if (objectId == null)
            return AdapterResult.requires("Could not determine Graph object id from URL.");
        String token = decrypt(c.getAccessTokenEncrypted());
        String api = "https://graph.facebook.com/" + graphVersion + "/" + objectId + "/comments?fields=id,message,from,created_time&limit=100&access_token=" + token;
        ResponseEntity<String> resp = restTemplate.getForEntity(api, String.class);
        Map<String, Object> body;
        try {
            body = objectMapper.readValue(resp.getBody(), Map.class);
        } catch (Exception e) {
            return AdapterResult.requires("Failed to parse Graph response: " + e.getMessage());
        }
        List<Map<String, Object>> data = (List<Map<String, Object>>) body.getOrDefault("data", List.of());
        List<Map<String, Object>> records = new ArrayList<>();
        for (Map<String, Object> m : data) {
            Map<String, Object> from = (Map<String, Object>) m.get("from");
            records.add(Map.of(
                    "commentId", String.valueOf(m.get("id")),
                    "commentText", String.valueOf(m.getOrDefault("message", "")),
                    "username", from != null ? String.valueOf(from.getOrDefault("id", "")) : "",
                    "timestamp", String.valueOf(m.getOrDefault("created_time", ""))));
        }
        return AdapterResult.ok(records);
    }

    private String extractObjectId(String url) {
        try {
            String u = new java.net.URI(url).getPath();
            String[] parts = u.split("/");
            for (int i = parts.length - 1; i >= 0; i--) if (!parts[i].isBlank()) return parts[i];
        } catch (Exception ignored) {}
        return null;
    }

    private String decrypt(String enc) {
        if (!hasText(enc)) return null;
        try { return encryptionService.decrypt(enc); } catch (Exception e) { return null; }
    }

    private boolean hasText(String s) { return s != null && !s.isBlank(); }
}