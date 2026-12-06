package com.househunt.service;

import com.househunt.dto.ai.LlmInvocationRequest;
import com.househunt.dto.ai.LlmInvocationResponse;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.AIAgentConfiguration;
import com.househunt.model.entity.LLMProviderConfiguration;
import com.househunt.model.entity.LLMUsageLog;
import com.househunt.repository.AIAgentConfigurationRepository;
import com.househunt.repository.LLMUsageLogRepository;
import com.househunt.service.ai.LLMProviderAdapter;
import com.househunt.service.ai.LLMProviderFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central execution service. All AI agents call this; it resolves the agent's
 * primary provider, applies fallback on transient failures, and records usage.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LLMExecutionService {

    private final LLMConfigurationService configService;
    private final LLMProviderFactory providerFactory;
    private final AIAgentConfigurationRepository agentRepository;
    private final LLMUsageLogRepository usageLogRepository;

    private final Map<Long, AIAgentConfiguration> agentCache = new ConcurrentHashMap<>();

    /** Execute a prompt for a configured agent (with fallback). */
    public LlmInvocationResponse execute(Long agentId, String prompt) {
        AIAgentConfiguration agent = agentCache.computeIfAbsent(agentId,
                id -> agentRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Agent not found")));
        if (Boolean.FALSE.equals(agent.getEnabled()))
            throw new IllegalStateException("Agent is disabled");

        LlmInvocationRequest req = LlmInvocationRequest.builder()
                .system(agent.getSystemInstructions())
                .prompt(prompt)
                .temperature(agent.getTemperature())
                .maxTokens(agent.getMaxTokens())
                .build();

        return executeWithFallback(agent, req);
    }

    /** Execute a prompt directly against a provider. */
    public LlmInvocationResponse executeProvider(Long providerId, String prompt) {
        LLMProviderConfiguration p = configService.getProvider(providerId);
        LlmInvocationRequest req = LlmInvocationRequest.builder().prompt(prompt)
                .temperature(p.getTemperature()).maxTokens(p.getMaxTokens()).build();
        return call(p, req, null, false);
    }

    private LlmInvocationResponse executeWithFallback(AIAgentConfiguration agent, LlmInvocationRequest req) {
        LLMProviderConfiguration primary = configService.getProvider(agent.getPrimaryProviderId());
        try {
            return call(primary, req, agent.getId(), false);
        } catch (Exception e) {
            if (isPermanent(e) || agent.getFallbackProviderId() == null) {
                logUsage(agent.getId(), primary, req, null, e, false);
                throw e;
            }
            log.warn("Primary provider {} failed ({}); trying fallback", primary.getName(), e.getMessage());
            LLMProviderConfiguration fallback = configService.getProvider(agent.getFallbackProviderId());
            LlmInvocationResponse r = call(fallback, req, agent.getId(), true);
            logUsage(agent.getId(), primary, req, null, e, true);
            return r;
        }
    }

    private LlmInvocationResponse call(LLMProviderConfiguration p, LlmInvocationRequest req, Long agentId, boolean fallback) {
        LLMProviderConfiguration decrypted = configService.decryptedCopy(p);
        LLMProviderAdapter adapter = providerFactory.get(p.getProviderType());
        long start = System.currentTimeMillis();
        try {
            LlmInvocationResponse r = adapter.chat(decrypted, req);
            r.setFallback(fallback);
            logUsage(agentId, p, req, r, null, fallback);
            return r;
        } catch (Exception e) {
            logUsage(agentId, p, req, null, e, fallback);
            throw e;
        }
    }

    private boolean isPermanent(Exception e) {
        String m = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        return m.contains("401") || m.contains("403") || m.contains("auth") || m.contains("invalid model") || m.contains("404");
    }

    private void logUsage(Long agentId, LLMProviderConfiguration p, LlmInvocationRequest req, LlmInvocationResponse r, Exception e, boolean fallback) {
        try {
            usageLogRepository.save(LLMUsageLog.builder()
                    .agentId(agentId)
                    .providerId(p.getId())
                    .model(p.getModelIdentifier())
                    .promptTokens(r != null ? r.getPromptTokens() : null)
                    .completionTokens(r != null ? r.getCompletionTokens() : null)
                    .latencyMs(r != null ? r.getLatencyMs() : null)
                    .success(r != null)
                    .fallback(fallback)
                    .error(e != null ? e.getMessage() : null)
                    .build());
        } catch (Exception ex) {
            log.debug("Usage log failed: {}", ex.getMessage());
        }
    }

    public void invalidateAgent(Long agentId) { agentCache.remove(agentId); }
}