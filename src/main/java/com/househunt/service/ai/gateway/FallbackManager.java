package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.*;
import com.househunt.model.entity.ai.AiModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FallbackManager {

    private final ModelRegistry modelRegistry;
    private final ProviderRegistry providerRegistry;
    private final ModelRouter modelRouter;
    private final Map<String, CircuitBreaker> circuitBreakers = new HashMap<>();

    public FallbackManager(ModelRegistry modelRegistry, ProviderRegistry providerRegistry, ModelRouter modelRouter) {
        this.modelRegistry = modelRegistry;
        this.providerRegistry = providerRegistry;
        this.modelRouter = modelRouter;
    }

    @Transactional
    public LlmResponse executeWithFallback(ModelRouter.RoutePlan plan) {
        List<ModelRouter.RouteCandidate> chain = plan.getChain();
        String taskKey = plan.getTaskKey();
        List<String> fallbackChain = new ArrayList<>();
        Exception lastError = null;

        for (int i = 0; i < chain.size(); i++) {
            ModelRouter.RouteCandidate candidate = chain.get(i);
            AiModel model = candidate.getModel();
            String providerKey = providerRegistry.resolveProviderName(candidate.getProviderId());
            fallbackChain.add(providerKey + "/" + model.getModelIdentifier());

            if (isCircuitOpen(providerKey)) {
                log.warn("Circuit breaker open for {}, skipping", providerKey);
                lastError = new AiGatewayException("Circuit breaker open for " + providerKey,
                        providerKey, model.getModelIdentifier(), false, null);
                continue;
            }

            LlmRequest routedRequest = modelRouter.applyRouteDefaults(plan.getOriginalRequest(), candidate);

            try {
                String providerName = providerRegistry.resolveProviderName(candidate.getProviderId());
                LlmProvider provider = providerRegistry.get(providerName);
                if (!provider.supportsCapability(Capability.TEXT_GENERATION)) {
                    throw new AiGatewayException("Provider " + provider.getProviderName() + " does not support text generation",
                            provider.getProviderName(), model.getModelIdentifier(), false, null);
                }
                if (routedRequest.getJsonSchema() != null && !provider.supportsCapability(Capability.STRUCTURED_JSON)) {
                    throw new AiGatewayException("Provider " + provider.getProviderName() + " does not support structured JSON output",
                            provider.getProviderName(), model.getModelIdentifier(), false, null);
                }
                if (routedRequest.getImages() != null && !routedRequest.getImages().isEmpty()
                        && !provider.supportsCapability(Capability.IMAGE_INPUTS)) {
                    throw new AiGatewayException("Provider " + provider.getProviderName() + " does not support image inputs",
                            provider.getProviderName(), model.getModelIdentifier(), false, null);
                }

                LlmResponse response = provider.generate(routedRequest).get(
                        routedRequest.getTimeoutSeconds() != null ? routedRequest.getTimeoutSeconds() : 60, TimeUnit.SECONDS);

                recordCircuitSuccess(providerKey);
                response.setFallbackUsed(i > 0);
                modelRegistry.recordTest(model.getId(), true, response.getDurationMs());
                log.info("Task {} completed via {}/{} (attempt {})", taskKey, providerKey, model.getModelIdentifier(), (i + 1));
                return response;

            } catch (AiGatewayException e) {
                lastError = e;
                recordCircuitFailure(providerKey, e);
                modelRegistry.recordTest(model.getId(), false, null);
                log.warn("Attempt {}/{} failed for task {} via {}/{}: {}", (i + 1), chain.size(), taskKey,
                        providerKey, model.getModelIdentifier(), e.getMessage());
                if (!Boolean.TRUE.equals(e.getRetryable())) {
                    break;
                }
                continue;
            } catch (Exception e) {
                lastError = e;
                recordCircuitFailure(providerKey, new AiGatewayException(e.getMessage(), e));
                modelRegistry.recordTest(model.getId(), false, null);
                log.error("Attempt {}/{} failed for task {} via {}/{}", (i + 1), chain.size(), taskKey,
                        providerKey, model.getModelIdentifier(), e.getMessage());
                continue;
            }
        }

        StringBuilder chainStr = new StringBuilder();
        for (String s : fallbackChain) chainStr.append(s).append(" -> ");
        throw new AiGatewayException("All fallback attempts exhausted for task " + taskKey +
                ". Chain: " + chainStr + ". Last error: " + (lastError != null ? lastError.getMessage() : "unknown"),
                null, null, false, null);
    }

    private boolean isCircuitOpen(String key) {
        CircuitBreaker cb = circuitBreakers.get(key);
        return cb != null && cb.isOpen();
    }

    private void recordCircuitSuccess(String key) {
        CircuitBreaker cb = circuitBreakers.get(key);
        if (cb != null) cb.recordSuccess();
    }

    private void recordCircuitFailure(String key, AiGatewayException e) {
        circuitBreakers.computeIfAbsent(key, k -> new CircuitBreaker()).recordFailure(e);
    }

    private static class CircuitBreaker {
        private int consecutiveFailures = 0;
        private long lastFailureTime = 0;
        private static final int THRESHOLD = 5;
        private static final long RESET_MS = TimeUnit.SECONDS.toMillis(300);

        private boolean isOpen() {
            if (consecutiveFailures < THRESHOLD) return false;
            if (System.currentTimeMillis() - lastFailureTime > RESET_MS) {
                consecutiveFailures = 0;
                return false;
            }
            return true;
        }

        private void recordFailure(AiGatewayException e) {
            consecutiveFailures++;
            lastFailureTime = System.currentTimeMillis();
        }

        private void recordSuccess() {
            consecutiveFailures = 0;
        }
    }
}
