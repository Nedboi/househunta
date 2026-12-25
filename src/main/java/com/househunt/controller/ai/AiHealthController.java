package com.househunt.controller.ai;

import com.househunt.repository.ai.AiModelHealthRepository;
import com.househunt.model.entity.ai.AiModelHealth;
import com.househunt.service.ai.gateway.ModelRegistry;
import com.househunt.service.ai.gateway.ProviderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v1/ai/health")
@RequiredArgsConstructor
@Slf4j
public class AiHealthController {

    private final AiModelHealthRepository healthRepository;
    private final ModelRegistry modelRegistry;
    private final ProviderRegistry providerRegistry;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> health() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (var h : healthRepository.findAll()) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", h.getId());
            m.put("modelId", h.getModelId());
            m.put("providerName", h.getProviderName());
            m.put("modelIdentifier", h.getModelIdentifier());
            m.put("status", h.getStatus());
            m.put("isReachable", h.getIsReachable());
            m.put("averageLatencyMs", h.getAverageLatencyMs());
            m.put("lastSuccessfulRequest", h.getLastSuccessfulRequest());
            m.put("lastError", h.getLastError());
            m.put("recentErrorCount", h.getRecentErrorCount());
            m.put("rateLimited", h.getRateLimited());
            m.put("rateLimitReset", h.getRateLimitReset());
            m.put("checkedAt", h.getCheckedAt());
            m.put("errorMessage", h.getErrorMessage());
            result.add(m);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> summary() {
        List<AiModelHealth> all = healthRepository.findAll();
        long healthy = all.stream().filter(h -> "HEALTHY".equals(h.getStatus())).count();
        long degraded = all.stream().filter(h -> "DEGRADED".equals(h.getStatus())).count();
        long unavailable = all.stream().filter(h -> "UNAVAILABLE".equals(h.getStatus())).count();
        Map<String, Object> summary = new HashMap<>();
        summary.put("total", all.size());
        summary.put("healthy", healthy);
        summary.put("degraded", degraded);
        summary.put("unavailable", unavailable);
        return ResponseEntity.ok(summary);
    }

    @PostMapping("/check")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> checkAll() {
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (var m : modelRegistry.listAvailableModels()) {
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    String providerName = providerRegistry.resolveProviderName(m.getProviderId());
                    var provider = providerRegistry.get(providerName);
                    var health = provider.healthCheck().get(30, TimeUnit.SECONDS);
                    AiModelHealth h = AiModelHealth.builder()
                            .modelId(m.getId())
                            .providerName(health.getProvider())
                            .modelIdentifier(health.getModel())
                            .status(health.getStatus())
                            .isReachable(health.getReachable())
                            .averageLatencyMs(health.getLatencyMs() != null ? health.getLatencyMs().intValue() : null)
                            .lastSuccessfulRequest(health.getReachable() ? new java.util.Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime() : null)
                            .lastError(health.getReachable() ? null : new java.util.Date().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                            .recentErrorCount(health.getReachable() ? 0 : 1)
                            .rateLimited(health.getRateLimited())
                            .checkedAt(java.time.LocalDateTime.now())
                            .checkSource("manual")
                            .errorMessage(health.getErrorMessage())
                            .build();
                    healthRepository.save(h);
                } catch (Exception e) {
                    log.warn("Health check failed for model {}", m.getModelIdentifier(), e);
                }
            }));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        return ResponseEntity.ok(Map.of("status", "checked", "count", futures.size()));
    }

    @Scheduled(fixedDelayString = "${ai.health.check.interval-seconds:300}")
    @Transactional
    public void scheduledHealthCheck() {
        checkAll();
    }
}
