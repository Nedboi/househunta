package com.househunt.service.ai.gateway;

import com.househunt.model.entity.ai.AiUsageLog;
import com.househunt.repository.ai.AiUsageLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class TokenUsageTracker {

    private final AiUsageLogRepository usageLogRepository;
    private final CostCalculator costCalculator;

    public TokenUsageTracker(AiUsageLogRepository usageLogRepository, CostCalculator costCalculator) {
        this.usageLogRepository = usageLogRepository;
        this.costCalculator = costCalculator;
    }

    @Transactional
    public AiUsageLog trackUsage(String requestId, String providerName, String modelIdentifier,
                                 String taskKey, String workerName, Integer inputTokens, Integer outputTokens,
                                 Long durationMs, String status) {
        Double estimatedCost = costCalculator.calculateCost(providerName, modelIdentifier, inputTokens, outputTokens);
        AiUsageLog log = AiUsageLog.builder()
                .requestId(requestId)
                .providerName(providerName)
                .modelIdentifier(modelIdentifier)
                .taskKey(taskKey)
                .workerName(workerName)
                .inputTokens(inputTokens != null ? inputTokens : 0)
                .outputTokens(outputTokens != null ? outputTokens : 0)
                .estimatedCost(estimatedCost != null ? java.math.BigDecimal.valueOf(costCalculator.round(estimatedCost)) : java.math.BigDecimal.ZERO)
                .durationMs(durationMs)
                .status(status != null ? status : "SUCCESS")
                .build();
        AiUsageLog saved = usageLogRepository.save(log);
        org.slf4j.LoggerFactory.getLogger(TokenUsageTracker.class).info("Tracked AI usage: {} {} in/out tokens cost={} status={}", providerName, modelIdentifier,
                saved.getEstimatedCost(), status);
        return saved;
    }
}
