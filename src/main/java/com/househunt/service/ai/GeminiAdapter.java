package com.househunt.service.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.dto.ai.LlmInvocationRequest;
import com.househunt.dto.ai.LlmInvocationResponse;
import com.househunt.model.entity.LLMProviderConfiguration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/** Adapter for Google Gemini. */
@Component
@RequiredArgsConstructor
public class GeminiAdapter implements LLMProviderAdapter {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public LlmInvocationResponse chat(LLMProviderConfiguration p, LlmInvocationRequest req) {
        long start = System.currentTimeMillis();
        String base = p.getApiBaseUrl() != null ? p.getApiBaseUrl() : "https://generativelanguage.googleapis.com";
        String url = trimSlash(base) + "/v1beta/models/" + p.getModelIdentifier()
                + ":generateContent?key=" + p.getApiKeyEncrypted();

        Map<String, Object> body = new HashMap<>();
        body.put("contents", List.of(Map.of("parts", List.of(Map.of("text", req.getPrompt() == null ? "" : req.getPrompt())))));
        if (req.getSystem() != null && !req.getSystem().isBlank())
            body.put("systemInstruction", Map.of("parts", List.of(Map.of("text", req.getSystem()))));
        Map<String, Object> gen = new HashMap<>();
        gen.put("temperature", req.getTemperature() != null ? req.getTemperature() : p.getTemperature());
        gen.put("maxOutputTokens", req.getMaxTokens() != null ? req.getMaxTokens() : p.getMaxTokens());
        body.put("generationConfig", gen);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(body, headers), String.class);
        try {
            JsonNode root = objectMapper.readTree(resp.getBody());
            JsonNode parts = root.path("candidates").get(0).path("content").path("parts");
            String text = parts.get(0).path("text").asText();
            JsonNode usage = root.path("usageMetadata");
            return LlmInvocationResponse.builder()
                    .content(text)
                    .promptTokens(usage.path("promptTokenCount").asInt(0))
                    .completionTokens(usage.path("candidatesTokenCount").asInt(0))
                    .providerId(p.getId()).model(p.getModelIdentifier())
                    .latencyMs(System.currentTimeMillis() - start).build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Gemini response: " + e.getMessage());
        }
    }

    private String trimSlash(String s) { return s.endsWith("/") ? s.substring(0, s.length() - 1) : s; }
}