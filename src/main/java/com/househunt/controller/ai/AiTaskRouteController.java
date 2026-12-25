package com.househunt.controller.ai;

import com.househunt.model.entity.ai.AiTaskRoute;
import com.househunt.model.entity.ai.AiFallbackRoute;
import com.househunt.repository.ai.AiTaskRouteRepository;
import com.househunt.repository.ai.AiFallbackRouteRepository;
import com.househunt.service.ai.gateway.AiGatewayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/ai/routes")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiTaskRouteController {

    private final AiTaskRouteRepository routeRepository;
    private final AiFallbackRouteRepository fallbackRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listRoutes() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiTaskRoute r : routeRepository.findByIsActiveTrue()) {
            result.add(routeToMap(r));
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> addRoute(@RequestBody Map<String, Object> body) {
        AiTaskRoute route = AiTaskRoute.builder()
                .taskKey((String) body.get("taskKey"))
                .taskName((String) body.get("taskName"))
                .description((String) body.get("description"))
                .primaryProviderId(body.containsKey("primaryProviderId") ? ((Number) body.get("primaryProviderId")).longValue() : null)
                .primaryModelId(body.containsKey("primaryModelId") ? ((Number) body.get("primaryModelId")).longValue() : null)
                .secondaryProviderId(body.containsKey("secondaryProviderId") ? ((Number) body.get("secondaryProviderId")).longValue() : null)
                .secondaryModelId(body.containsKey("secondaryModelId") ? ((Number) body.get("secondaryModelId")).longValue() : null)
                .fallbackModelId(body.containsKey("fallbackModelId") ? ((Number) body.get("fallbackModelId")).longValue() : null)
                .maxTokens(body.containsKey("maxTokens") ? ((Number) body.get("maxTokens")).intValue() : null)
                .temperature(body.containsKey("temperature") ? new java.math.BigDecimal(body.get("temperature").toString()) : null)
                .timeoutSeconds(body.containsKey("timeoutSeconds") ? ((Number) body.get("timeoutSeconds")).intValue() : 60)
                .maxRetries(body.containsKey("maxRetries") ? ((Number) body.get("maxRetries")).intValue() : 2)
                .preferredResponseFormat((String) body.getOrDefault("preferredResponseFormat", "text"))
                .maxCostPerTask(body.containsKey("maxCostPerTask") ? new java.math.BigDecimal(body.get("maxCostPerTask").toString()) : java.math.BigDecimal.ZERO)
                .isActive(body.containsKey("isActive") ? (Boolean) body.get("isActive") : true)
                .build();
        routeRepository.save(route);

        if (body.containsKey("fallbacks") && body.get("fallbacks") instanceof List<?> list) {
            int seq = 1;
            for (Object o : list) {
                if (!(o instanceof Map<?, ?> m)) {
                    continue;
                }
                AiFallbackRoute fr = AiFallbackRoute.builder()
                        .taskKey(route.getTaskKey())
                        .sequenceOrder(seq++)
                        .providerId(((Number) m.get("providerId")).longValue())
                        .modelId(((Number) m.get("modelId")).longValue())
                        .isActive(true)
                        .build();
                fallbackRepository.save(fr);
            }
        }
        return ResponseEntity.ok(Map.of("status", "created", "id", route.getId()));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateRoute(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        AiTaskRoute route = routeRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Route not found: " + id, null, null, false, null));
        if (body.containsKey("taskName")) route.setTaskName((String) body.get("taskName"));
        if (body.containsKey("description")) route.setDescription((String) body.get("description"));
        if (body.containsKey("primaryProviderId")) route.setPrimaryProviderId(((Number) body.get("primaryProviderId")).longValue());
        if (body.containsKey("primaryModelId")) route.setPrimaryModelId(((Number) body.get("primaryModelId")).longValue());
        if (body.containsKey("secondaryProviderId")) route.setSecondaryProviderId(((Number) body.get("secondaryProviderId")).longValue());
        if (body.containsKey("secondaryModelId")) route.setSecondaryModelId(((Number) body.get("secondaryModelId")).longValue());
        if (body.containsKey("fallbackModelId")) route.setFallbackModelId(((Number) body.get("fallbackModelId")).longValue());
        if (body.containsKey("maxTokens")) route.setMaxTokens(((Number) body.get("maxTokens")).intValue());
        if (body.containsKey("temperature")) route.setTemperature(new java.math.BigDecimal(body.get("temperature").toString()));
        if (body.containsKey("timeoutSeconds")) route.setTimeoutSeconds(((Number) body.get("timeoutSeconds")).intValue());
        if (body.containsKey("maxRetries")) route.setMaxRetries(((Number) body.get("maxRetries")).intValue());
        if (body.containsKey("preferredResponseFormat")) route.setPreferredResponseFormat((String) body.get("preferredResponseFormat"));
        if (body.containsKey("maxCostPerTask")) route.setMaxCostPerTask(new java.math.BigDecimal(body.get("maxCostPerTask").toString()));
        if (body.containsKey("isActive")) route.setIsActive((Boolean) body.get("isActive"));
        routeRepository.save(route);
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteRoute(@PathVariable Long id) {
        AiTaskRoute route = routeRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Route not found: " + id, null, null, false, null));
        List<AiFallbackRoute> fallbacks = fallbackRepository.findByTaskKeyAndIsActiveTrueOrderBySequenceOrderAsc(route.getTaskKey());
        fallbackRepository.deleteAll(fallbacks);
        routeRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    @GetMapping("/{taskKey}")
    public ResponseEntity<Map<String, Object>> getRoute(@PathVariable String taskKey) {
        AiTaskRoute route = routeRepository.findByTaskKey(taskKey)
                .orElseThrow(() -> new AiGatewayException("Route not found: " + taskKey, null, null, false, null));
        return ResponseEntity.ok(routeToMap(route));
    }

    @PostMapping("/default-tasks")
    @Transactional
    public ResponseEntity<?> seedDefaultTasks() {
        String[][] tasks = {
                {"property_extraction", "Property Extraction", "Extract structured property data from WhatsApp ads"},
                {"property_classification", "Property Classification", "Classify property type and transaction"},
                {"agent_identification", "Agent Identification", "Identify or auto-register agents"},
                {"property_description_generation", "Property Description Generation", "Generate property descriptions"},
                {"seo_article_generation", "SEO Article Generation", "Generate SEO articles"},
                {"seo_metadata_generation", "SEO Metadata Generation", "Generate SEO metadata"},
                {"location_content_generation", "Location Content Generation", "Generate location content"},
                {"social_media_caption_generation", "Social Media Caption Generation", "Generate social captions"},
                {"tiktok_script_generation", "TikTok Script Generation", "Generate TikTok scripts"},
                {"image_understanding", "Image Understanding", "Analyze property images"},
                {"market_intelligence", "Market Intelligence", "Market analysis and insights"},
                {"general_reasoning", "General Reasoning", "General purpose reasoning"}
        };
        for (String[] t : tasks) {
            if (routeRepository.findByTaskKey(t[0]).isEmpty()) {
                AiTaskRoute route = AiTaskRoute.builder()
                        .taskKey(t[0]).taskName(t[1]).description(t[2])
                        .timeoutSeconds(60).maxRetries(2)
                        .preferredResponseFormat("text")
                        .maxCostPerTask(java.math.BigDecimal.ZERO).isActive(true).build();
                routeRepository.save(route);
            }
        }
        return ResponseEntity.ok(Map.of("status", "seeded", "count", tasks.length));
    }

    private Map<String, Object> routeToMap(AiTaskRoute r) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", r.getId());
        item.put("taskKey", r.getTaskKey());
        item.put("taskName", r.getTaskName());
        item.put("description", r.getDescription());
        item.put("primaryProviderId", r.getPrimaryProviderId());
        item.put("primaryModelId", r.getPrimaryModelId());
        item.put("secondaryProviderId", r.getSecondaryProviderId());
        item.put("secondaryModelId", r.getSecondaryModelId());
        item.put("fallbackModelId", r.getFallbackModelId());
        item.put("maxTokens", r.getMaxTokens());
        item.put("temperature", r.getTemperature());
        item.put("timeoutSeconds", r.getTimeoutSeconds());
        item.put("maxRetries", r.getMaxRetries());
        item.put("preferredResponseFormat", r.getPreferredResponseFormat());
        item.put("maxCostPerTask", r.getMaxCostPerTask());
        item.put("isActive", r.getIsActive());
        item.put("fallbacks", fallbackRepository.findByTaskKeyAndIsActiveTrueOrderBySequenceOrderAsc(r.getTaskKey()));
        return item;
    }
}
