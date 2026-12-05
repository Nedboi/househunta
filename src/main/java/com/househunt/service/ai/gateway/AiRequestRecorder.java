package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.LlmResponse;
import com.househunt.model.entity.ai.AiRequest;
import com.househunt.repository.ai.AiRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
public class AiRequestRecorder {

    private final AiRequestRepository requestRepository;
    private final TokenUsageTracker usageTracker;

    public AiRequestRecorder(AiRequestRepository requestRepository, TokenUsageTracker usageTracker) {
        this.requestRepository = requestRepository;
        this.usageTracker = usageTracker;
    }

    @Transactional
    public AiRequest recordRequest(String requestId, String taskKey, String workerName, String providerName,
                                   String modelIdentifier, String systemPrompt, String userPrompt,
                                   String responseFormat) {
        AiRequest req = AiRequest.builder()
                .requestId(requestId != null ? requestId : UUID.randomUUID().toString())
                .taskKey(taskKey)
                .workerName(workerName)
                .providerName(providerName)
                .modelIdentifier(modelIdentifier)
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .responseFormat(responseFormat)
                .status("PENDING")
                .build();
        return requestRepository.save(req);
    }

    @Transactional
    public AiRequest completeRequest(AiRequest request, LlmResponse response) {
        request.setResponseContent(response.getContent());
        request.setInputTokens(response.getInputTokens());
        request.setOutputTokens(response.getOutputTokens());
        request.setEstimatedCost(response.getEstimatedCost() != null ? java.math.BigDecimal.valueOf(response.getEstimatedCost()) : null);
        request.setDurationMs(response.getDurationMs());
        request.setStatus(response.getSuccess() != null && response.getSuccess() ? "SUCCESS" : "FAILED");
        request.setErrorMessage(response.getError());
        request.setFallbackChain(response.getFallbackUsed() != null && response.getFallbackUsed() ? "fallback_used" : null);
        AiRequest saved = requestRepository.save(request);

        usageTracker.trackUsage(request.getRequestId(), response.getProvider(), response.getModel(),
                request.getTaskKey(), request.getWorkerName(),
                response.getInputTokens(), response.getOutputTokens(), response.getDurationMs(),
                request.getStatus());
        return saved;
    }

    @Transactional
    public AiRequest failRequest(AiRequest request, Throwable error) {
        request.setStatus("FAILED");
        request.setErrorMessage(error.getMessage());
        AiRequest saved = requestRepository.save(request);
        usageTracker.trackUsage(request.getRequestId(), request.getProviderName(), request.getModelIdentifier(),
                request.getTaskKey(), request.getWorkerName(), 0, 0, null, "FAILED");
        return saved;
    }
}
