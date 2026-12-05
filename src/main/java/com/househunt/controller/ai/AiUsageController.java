package com.househunt.controller.ai;

import com.househunt.repository.ai.AiUsageLogRepository;
import com.househunt.repository.ai.AiRequestRepository;
import com.househunt.repository.ai.AiUsageLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/ai/usage")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiUsageController {

    private final AiUsageLogRepository usageLogRepository;
    private final AiRequestRepository requestRepository;
    private final AiUsageLimitRepository usageLimitRepository;

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRequests", requestRepository.count());
        summary.put("totalUsageLogs", usageLogRepository.count());
        List<Object[]> perProvider = usageLogRepository.findAll().stream()
                .collect(java.util.stream.Collectors.groupingBy(u -> u.getProviderName() == null ? "unknown" : u.getProviderName()))
                .entrySet().stream().map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("provider", e.getKey());
                    m.put("requestCount", e.getValue().size());
                    m.put("totalInputTokens", e.getValue().stream().mapToInt(u -> u.getInputTokens() == null ? 0 : u.getInputTokens()).sum());
                    m.put("totalOutputTokens", e.getValue().stream().mapToInt(u -> u.getOutputTokens() == null ? 0 : u.getOutputTokens()).sum());
                    double cost = e.getValue().stream().mapToDouble(u -> u.getEstimatedCost() == null ? 0.0 : u.getEstimatedCost().doubleValue()).sum();
                    m.put("estimatedCost", cost);
                    return m;
                }).toList().stream().map(m -> (Object[]) new Object[]{
                    m.get("provider"), m.get("requestCount"), m.get("totalInputTokens"),
                    m.get("totalOutputTokens"), m.get("estimatedCost")
                }).toList();
        summary.put("perProvider", perProvider);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<Map<String, Object>>> recent(@RequestParam(defaultValue = "50") int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (var u : usageLogRepository.findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime.now().minusDays(7))) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("requestId", u.getRequestId());
            m.put("providerName", u.getProviderName());
            m.put("modelIdentifier", u.getModelIdentifier());
            m.put("taskKey", u.getTaskKey());
            m.put("workerName", u.getWorkerName());
            m.put("inputTokens", u.getInputTokens());
            m.put("outputTokens", u.getOutputTokens());
            m.put("estimatedCost", u.getEstimatedCost());
            m.put("status", u.getStatus());
            m.put("createdAt", u.getCreatedAt());
            result.add(m);
            if (result.size() >= limit) break;
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/limits")
    public ResponseEntity<List<Map<String, Object>>> limits() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (var l : usageLimitRepository.findByIsActiveTrue()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", l.getId());
            m.put("scopeType", l.getScopeType());
            m.put("scopeKey", l.getScopeKey());
            m.put("dailyTokenLimit", l.getDailyTokenLimit());
            m.put("monthlyTokenLimit", l.getMonthlyTokenLimit());
            m.put("maxSpendDecimal", l.getMaxSpendDecimal());
            m.put("currentSpendDecimal", l.getCurrentSpendDecimal());
            m.put("alertThresholdPercent", l.getAlertThresholdPercent());
            m.put("isActive", l.getIsActive());
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/limits")
    public ResponseEntity<?> setLimit(@RequestBody Map<String, Object> body) {
        var l = com.househunt.model.entity.ai.AiUsageLimit.builder()
                .scopeType((String) body.get("scopeType"))
                .scopeKey((String) body.get("scopeKey"))
                .dailyTokenLimit(body.containsKey("dailyTokenLimit") ? ((Number) body.get("dailyTokenLimit")).longValue() : null)
                .monthlyTokenLimit(body.containsKey("monthlyTokenLimit") ? ((Number) body.get("monthlyTokenLimit")).longValue() : null)
                .maxSpendDecimal(body.containsKey("maxSpendDecimal") ? new java.math.BigDecimal(body.get("maxSpendDecimal").toString()) : null)
                .maxSpendCurrency(body.containsKey("maxSpendCurrency") ? (String) body.get("maxSpendCurrency") : "USD")
                .alertThresholdPercent(body.containsKey("alertThresholdPercent") ? ((Number) body.get("alertThresholdPercent")).intValue() : 80)
                .isActive(true)
                .build();
        usageLimitRepository.save(l);
        return ResponseEntity.ok(Map.of("status", "created", "id", l.getId()));
    }
}
