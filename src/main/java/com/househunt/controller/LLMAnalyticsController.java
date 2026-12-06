package com.househunt.controller;

import com.househunt.dto.response.ApiResponse;
import com.househunt.model.entity.LLMUsageLog;
import com.househunt.repository.LLMUsageLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/** Admin: AI usage analytics. */
@RestController
@RequestMapping("/api/admin/ai")
@RequiredArgsConstructor
public class LLMAnalyticsController {

    private final LLMUsageLogRepository usageLogRepository;

    @GetMapping("/analytics")
    public ApiResponse<Map<String, Object>> analytics(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String agent) {

        LocalDateTime f = from != null ? LocalDateTime.parse(from + "T00:00:00") : LocalDateTime.now().minusDays(30);
        LocalDateTime t = to != null ? LocalDateTime.parse(to + "T23:59:59") : LocalDateTime.now();
        List<LLMUsageLog> logs = usageLogRepository.findByCreatedAtBetween(f, t).stream()
                .filter(l -> provider == null || String.valueOf(l.getProviderId()).equals(provider))
                .filter(l -> agent == null || String.valueOf(l.getAgentId()).equals(agent))
                .collect(Collectors.toList());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalRequests", logs.size());
        out.put("successful", logs.stream().filter(l -> Boolean.TRUE.equals(l.getSuccess())).count());
        out.put("failed", logs.stream().filter(l -> !Boolean.TRUE.equals(l.getSuccess())).count());
        out.put("fallbacks", logs.stream().filter(l -> Boolean.TRUE.equals(l.getFallback())).count());
        out.put("promptTokens", logs.stream().mapToInt(l -> l.getPromptTokens() == null ? 0 : l.getPromptTokens()).sum());
        out.put("completionTokens", logs.stream().mapToInt(l -> l.getCompletionTokens() == null ? 0 : l.getCompletionTokens()).sum());
        out.put("avgLatencyMs", logs.stream().filter(l -> l.getLatencyMs() != null)
                .mapToLong(LLMUsageLog::getLatencyMs).average().orElse(0));
        out.put("byProvider", logs.stream().collect(Collectors.groupingBy(l -> String.valueOf(l.getProviderId()), Collectors.counting())));
        out.put("byModel", logs.stream().collect(Collectors.groupingBy(l -> String.valueOf(l.getModel()), Collectors.counting())));
        out.put("byAgent", logs.stream().collect(Collectors.groupingBy(l -> String.valueOf(l.getAgentId()), Collectors.counting())));
        return ApiResponse.success(out);
    }

    @GetMapping("/usage")
    public ApiResponse<List<LLMUsageLog>> usage(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        LocalDateTime f = from != null ? LocalDateTime.parse(from + "T00:00:00") : LocalDateTime.now().minusDays(7);
        LocalDateTime t = to != null ? LocalDateTime.parse(to + "T23:59:59") : LocalDateTime.now();
        return ApiResponse.success(usageLogRepository.findByCreatedAtBetween(f, t));
    }
}