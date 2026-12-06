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

/** Adapter for Anthropic Claude. */
@Component
@RequiredArgsConstructor
public class AnthropicAdapter implements LLMProviderAdapter {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public LlmInvocationResponse chat(LLMProviderConfiguration p, LlmInvocationRequest req) {
        long start = System.currentTimeMillis();
        String base = p.getApiBaseUrl() != null ? p.getApiBaseUrl() : "https://api.anthropic.com";
        String url = trimSlash(base) + "/v1/messages";

        Map<String, Object> body = new HashMap<>();
        body.put("model", p.getModelIdentifier());
        body.put("max_tokens", req.getMaxTokens() != null ? req.getMaxTokens() : p.getMaxTokens());
        body.put("temperature", req.getTemperature() != null ? req.getTemperature() : p.getTemperature());
        if (req.getSystem() != null && !req.getSystem().isBlank())
            body.put("system", req.getSystem());
        body.put("messages", List.of(Map.of("role", "user", "content", req.getPrompt() == null ? "" : req.getPrompt())));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", p.getApiKeyEncrypted());
        headers.set("anthropic-version", "2023-06-01");

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(body, headers), String.class);
        try {
            JsonNode root = objectMapper.readTree(resp.getBody());
            String text = root.path("content").get(0).path("text").asText();
            JsonNode usage = root.path("usage");
            return LlmInvocationResponse.builder()
                    .content(text)
                    .promptTokens(usage.path("input_tokens").asInt(0))
                    .completionTokens(usage.path("output_tokens").asInt(0))
                    .providerId(p.getId()).model(p.getModelIdentifier())
                    .latencyMs(System.currentTimeMillis() - start).build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Anthropic response: " + e.getMessage());
        }
    }

    private String trimSlash(String s) { return s.endsWith("/") ? s.substring(0, s.length() - 1) : s; }
}