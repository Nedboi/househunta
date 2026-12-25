package com.househunt.controller.ai;

import com.househunt.dto.ai.Capability;
import com.househunt.model.entity.ai.AiModel;
import com.househunt.repository.ai.AiModelRepository;
import com.househunt.repository.hh.AiProviderRepository;
import com.househunt.service.ai.gateway.ModelRegistry;
import com.househunt.service.ai.gateway.LlmGateway;
import com.househunt.service.ai.gateway.AiGatewayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ai/models")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiModelController {

    private final AiModelRepository modelRepository;
    private final AiProviderRepository providerRepository;
    private final ModelRegistry modelRegistry;
    private final LlmGateway llmGateway;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listModels() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiModel m : modelRepository.findAll()) {
            result.add(modelToMap(m));
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> addModel(@RequestBody Map<String, Object> body) {
        Long providerId = ((Number) body.get("providerId")).longValue();
        providerRepository.findById(providerId)
                .orElseThrow(() -> new AiGatewayException("Provider not found: " + providerId, null, null, false, null));
        AiModel model = AiModel.builder()
                .providerId(providerId)
                .name((String) body.get("name"))
                .modelIdentifier((String) body.get("modelIdentifier"))
                .apiEndpoint((String) body.get("apiEndpoint"))
                .description((String) body.get("description"))
                .contextWindow(body.containsKey("contextWindow") ? ((Number) body.get("contextWindow")).intValue() : null)
                .maxOutputTokens(body.containsKey("maxOutputTokens") ? ((Number) body.get("maxOutputTokens")).intValue() : null)
                .isFree(body.containsKey("isFree") ? (Boolean) body.get("isFree") : false)
                .supportsVision(body.containsKey("supportsVision") ? (Boolean) body.get("supportsVision") : false)
                .supportsReasoning(body.containsKey("supportsReasoning") ? (Boolean) body.get("supportsReasoning") : false)
                .supportsTools(body.containsKey("supportsTools") ? (Boolean) body.get("supportsTools") : false)
                .supportsStructuredOutput(body.containsKey("supportsStructuredOutput") ? (Boolean) body.get("supportsStructuredOutput") : false)
                .supportsStreaming(body.containsKey("supportsStreaming") ? (Boolean) body.get("supportsStreaming") : false)
                .supportsEmbeddings(body.containsKey("supportsEmbeddings") ? (Boolean) body.get("supportsEmbeddings") : false)
                .isAvailable(body.containsKey("isAvailable") ? (Boolean) body.get("isAvailable") : true)
                .isDefault(body.containsKey("isDefault") ? (Boolean) body.get("isDefault") : false)
                .build();
        List<String> caps = asStringList(body.get("capabilities"));
        List<Capability> capabilityList = caps.stream().map(Capability::valueOf).toList();
        AiModel saved = modelRegistry.registerModel(model, capabilityList);
        return ResponseEntity.ok(Map.of("status", "created", "id", saved.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getModel(@PathVariable Long id) {
        AiModel m = modelRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Model not found: " + id, null, null, false, null));
        return ResponseEntity.ok(modelToMap(m));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateModel(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        List<Capability> caps = body.containsKey("capabilities")
                ? asStringList(body.get("capabilities")).stream().map(Capability::valueOf).toList()
                : null;
        AiModel saved = modelRegistry.updateModel(id, toModelUpdates(body), caps);
        return ResponseEntity.ok(Map.of("status", "updated", "id", saved.getId()));
    }

    private List<String> asStringList(Object o) {
        if (o instanceof List<?> list) {
            List<String> result = new ArrayList<>();
            for (Object x : list) {
                if (x instanceof String s) {
                    result.add(s);
                }
            }
            return result;
        }
        return List.of();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteModel(@PathVariable Long id) {
        modelRegistry.deleteModel(id);
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    @PostMapping("/{id}/toggle")
    @Transactional
    public ResponseEntity<?> toggleModel(@PathVariable Long id) {
        AiModel m = modelRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Model not found: " + id, null, null, false, null));
        m.setIsAvailable(!m.getIsAvailable());
        modelRepository.save(m);
        return ResponseEntity.ok(Map.of("status", "toggled", "isAvailable", m.getIsAvailable()));
    }

    @PostMapping("/{id}/default")
    @Transactional
    public ResponseEntity<?> setDefaultModel(@PathVariable Long id) {
        modelRegistry.setDefaultModel(id);
        return ResponseEntity.ok(Map.of("status", "default_set"));
    }

    @PostMapping("/{id}/test")
    public ResponseEntity<?> testModel(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        String systemPrompt = body != null && body.containsKey("systemPrompt") ? (String) body.get("systemPrompt") : "You are a helpful assistant.";
        String userPrompt = body != null && body.containsKey("userPrompt") ? (String) body.get("userPrompt") : "Say hello.";
        try {
            com.househunt.dto.ai.LlmResponse resp = llmGateway.testModel(id, systemPrompt, userPrompt);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "provider", resp.getProvider(),
                    "model", resp.getModel(),
                    "response", resp.getContent(),
                    "durationMs", resp.getDurationMs(),
                    "inputTokens", resp.getInputTokens(),
                    "outputTokens", resp.getOutputTokens()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("status", "failed", "error", e.getMessage()));
        }
    }

    @GetMapping("/default")
    public ResponseEntity<Map<String, Object>> getDefaultModel() {
        Optional<AiModel> def = modelRegistry.getDefaultModel();
        if (def.isEmpty()) return ResponseEntity.ok(Map.of("default", null));
        return ResponseEntity.ok(modelToMap(def.get()));
    }

    private Map<String, Object> modelToMap(AiModel m) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", m.getId());
        item.put("providerId", m.getProviderId());
        item.put("name", m.getName());
        item.put("modelIdentifier", m.getModelIdentifier());
        item.put("apiEndpoint", m.getApiEndpoint());
        item.put("description", m.getDescription());
        item.put("contextWindow", m.getContextWindow());
        item.put("maxOutputTokens", m.getMaxOutputTokens());
        item.put("inputPricePer1m", m.getInputPricePer1m());
        item.put("outputPricePer1m", m.getOutputPricePer1m());
        item.put("isFree", m.getIsFree());
        item.put("supportsVision", m.getSupportsVision());
        item.put("supportsReasoning", m.getSupportsReasoning());
        item.put("supportsTools", m.getSupportsTools());
        item.put("supportsStructuredOutput", m.getSupportsStructuredOutput());
        item.put("supportsStreaming", m.getSupportsStreaming());
        item.put("supportsEmbeddings", m.getSupportsEmbeddings());
        item.put("isAvailable", m.getIsAvailable());
        item.put("isDefault", m.getIsDefault());
        item.put("lastSuccessfulTest", m.getLastSuccessfulTest());
        item.put("averageResponseTimeMs", m.getAverageResponseTimeMs());
        return item;
    }

    private AiModel toModelUpdates(Map<String, Object> body) {
        AiModel u = new AiModel();
        if (body.containsKey("name")) u.setName((String) body.get("name"));
        if (body.containsKey("modelIdentifier")) u.setModelIdentifier((String) body.get("modelIdentifier"));
        if (body.containsKey("apiEndpoint")) u.setApiEndpoint((String) body.get("apiEndpoint"));
        if (body.containsKey("description")) u.setDescription((String) body.get("description"));
        if (body.containsKey("contextWindow")) u.setContextWindow(((Number) body.get("contextWindow")).intValue());
        if (body.containsKey("maxOutputTokens")) u.setMaxOutputTokens(((Number) body.get("maxOutputTokens")).intValue());
        if (body.containsKey("inputPricePer1m")) u.setInputPricePer1m(new java.math.BigDecimal(body.get("inputPricePer1m").toString()));
        if (body.containsKey("outputPricePer1m")) u.setOutputPricePer1m(new java.math.BigDecimal(body.get("outputPricePer1m").toString()));
        if (body.containsKey("isFree")) u.setIsFree((Boolean) body.get("isFree"));
        if (body.containsKey("supportsVision")) u.setSupportsVision((Boolean) body.get("supportsVision"));
        if (body.containsKey("supportsReasoning")) u.setSupportsReasoning((Boolean) body.get("supportsReasoning"));
        if (body.containsKey("supportsTools")) u.setSupportsTools((Boolean) body.get("supportsTools"));
        if (body.containsKey("supportsStructuredOutput")) u.setSupportsStructuredOutput((Boolean) body.get("supportsStructuredOutput"));
        if (body.containsKey("supportsStreaming")) u.setSupportsStreaming((Boolean) body.get("supportsStreaming"));
        if (body.containsKey("supportsEmbeddings")) u.setSupportsEmbeddings((Boolean) body.get("supportsEmbeddings"));
        if (body.containsKey("isAvailable")) u.setIsAvailable((Boolean) body.get("isAvailable"));
        if (body.containsKey("isDefault")) u.setIsDefault((Boolean) body.get("isDefault"));
        return u;
    }
}
