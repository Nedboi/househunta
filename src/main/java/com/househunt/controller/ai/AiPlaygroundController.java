package com.househunt.controller.ai;

import com.househunt.dto.ai.LlmRequest;
import com.househunt.service.ai.gateway.LlmGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai/playground")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiPlaygroundController {

    private final LlmGateway llmGateway;

    @PostMapping("/test")
    public ResponseEntity<?> testModel(@RequestBody Map<String, Object> body) {
        String model = (String) body.get("model");
        String systemPrompt = (String) body.getOrDefault("systemPrompt", "You are a helpful assistant.");
        String userPrompt = (String) body.get("userPrompt");
        Double temperature = body.containsKey("temperature") ? Double.valueOf(body.get("temperature").toString()) : 0.3;
        Integer maxTokens = body.containsKey("maxTokens") ? ((Number) body.get("maxTokens")).intValue() : 1000;
        String responseFormat = (String) body.getOrDefault("responseFormat", "text");

        LlmRequest request = LlmRequest.builder()
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .responseFormat(responseFormat)
                .build();

        try {
            com.househunt.dto.ai.LlmResponse resp = llmGateway.generate(request, "playground", "admin");
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "provider", resp.getProvider(),
                    "model", resp.getModel(),
                    "response", resp.getContent(),
                    "durationMs", resp.getDurationMs(),
                    "inputTokens", resp.getInputTokens(),
                    "outputTokens", resp.getOutputTokens(),
                    "estimatedCost", resp.getEstimatedCost(),
                    "fallbackUsed", resp.getFallbackUsed(),
                    "requestId", resp.getRequestId()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("status", "failed", "error", e.getMessage()));
        }
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/compare")
    public ResponseEntity<?> compareModels(@RequestBody Map<String, Object> body) {
        String systemPrompt = (String) body.getOrDefault("systemPrompt", "You are a helpful assistant.");
        String userPrompt = (String) body.get("userPrompt");
        List<String> modelIds = (List<String>) body.get("modelIds");
        List<Map<String, Object>> results = new ArrayList<>();
        for (String id : modelIds) {
            try {
                com.househunt.dto.ai.LlmResponse resp = llmGateway.generate(
                        LlmRequest.builder().systemPrompt(systemPrompt).userPrompt(userPrompt)
                                .temperature(0.3).maxTokens(1000).responseFormat("text").build(),
                        "playground_compare", "admin");
            } catch (Exception ignored) {
                // continue comparing other models
            }
        }
        return ResponseEntity.ok(Map.of("status", "compare_endpoint", "results", results));
    }
}
