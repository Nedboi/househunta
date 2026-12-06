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

/** Adapter for OpenAI-compatible APIs (OpenAI, DeepSeek, Qwen, custom). */
@Component
@RequiredArgsConstructor
public class OpenAiCompatibleAdapter implements LLMProviderAdapter {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public LlmInvocationResponse chat(LLMProviderConfiguration p, LlmInvocationRequest req) {
        long start = System.currentTimeMillis();
        String base = p.getApiBaseUrl() != null ? p.getApiBaseUrl() : "https://api.openai.com/v1";
        String url = base.endsWith("/chat/completions") ? base : trimSlash(base) + "/chat/completions";

        Map<String, Object> body = new HashMap<>();
        body.put("model", p.getModelIdentifier());
        body.put("temperature", req.getTemperature() != null ? req.getTemperature() : p.getTemperature());
        body.put("max_tokens", req.getMaxTokens() != null ? req.getMaxTokens() : p.getMaxTokens());
        List<Map<String, String>> messages = new ArrayList<>();
        if (req.getSystem() != null && !req.getSystem().isBlank())
            messages.add(Map.of("role", "system", "content", req.getSystem()));
        messages.add(Map.of("role", "user", "content", req.getPrompt() == null ? "" : req.getPrompt()));
        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (p.getApiKeyEncrypted() != null) headers.setBearerAuth(p.getApiKeyEncrypted());

        ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.POST,
                new HttpEntity<>(body, headers), String.class);
        try {
            JsonNode root = objectMapper.readTree(resp.getBody());
            JsonNode msg = root.path("choices").get(0).path("message").path("content");
            JsonNode usage = root.path("usage");
            return LlmInvocationResponse.builder()
                    .content(msg.asText())
                    .promptTokens(usage.path("prompt_tokens").asInt(0))
                    .completionTokens(usage.path("completion_tokens").asInt(0))
                    .providerId(p.getId())
                    .model(p.getModelIdentifier())
                    .latencyMs(System.currentTimeMillis() - start)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse OpenAI-compatible response: " + e.getMessage());
        }
    }

    private String trimSlash(String s) { return s.endsWith("/") ? s.substring(0, s.length() - 1) : s; }
}