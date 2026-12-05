package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.*;
import com.househunt.model.entity.ai.AiRequest;
import com.househunt.model.entity.ai.AiPromptVersion;
import com.househunt.repository.ai.AiRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class LlmGateway {

    private final ModelRouter modelRouter;
    private final FallbackManager fallbackManager;
    private final ModelRegistry modelRegistry;
    private final ProviderRegistry providerRegistry;
    private final PromptManager promptManager;
    private final AiRequestRecorder requestRecorder;
    private final AiRequestRepository requestRepository;
    private AiResponseValidator responseValidator;

    @Autowired
    public LlmGateway(ModelRouter modelRouter, FallbackManager fallbackManager,
                      ModelRegistry modelRegistry, ProviderRegistry providerRegistry,
                      PromptManager promptManager, AiRequestRecorder requestRecorder,
                      AiRequestRepository requestRepository, AiResponseValidator responseValidator) {
        this.modelRouter = modelRouter;
        this.fallbackManager = fallbackManager;
        this.modelRegistry = modelRegistry;
        this.providerRegistry = providerRegistry;
        this.promptManager = promptManager;
        this.requestRecorder = requestRecorder;
        this.requestRepository = requestRepository;
        this.responseValidator = responseValidator;
    }

    public LlmGateway(ModelRouter modelRouter, FallbackManager fallbackManager,
                      ModelRegistry modelRegistry, ProviderRegistry providerRegistry,
                      PromptManager promptManager, AiRequestRecorder requestRecorder,
                      AiRequestRepository requestRepository) {
        this(modelRouter, fallbackManager, modelRegistry, providerRegistry,
             promptManager, requestRecorder, requestRepository, null);
    }

    @Transactional
    public LlmResponse generate(String taskKey, String systemPrompt, String userPrompt) {
        return generate(LlmRequest.builder()
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .responseFormat("text")
                .requestId(UUID.randomUUID().toString())
                .build(), taskKey, null);
    }

    @Transactional
    public LlmResponse generate(String taskKey, String systemPrompt, String userPrompt, String responseFormat) {
        return generate(LlmRequest.builder()
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .responseFormat(responseFormat)
                .requestId(UUID.randomUUID().toString())
                .build(), taskKey, null);
    }

    @Transactional
    public LlmResponse generate(LlmRequest request, String taskKey, String workerName) {
        String requestId = request.getRequestId() != null ? request.getRequestId() : UUID.randomUUID().toString();
        request.setRequestId(requestId);

        ModelRouter.RoutePlan plan = modelRouter.resolveRoute(taskKey, request);
        LlmResponse response = fallbackManager.executeWithFallback(plan);

        response = responseValidator.validate(response, request.getResponseFormat());

        AiRequest saved = requestRecorder.recordRequest(requestId, taskKey, workerName,
                response.getProvider(), response.getModel(),
                request.getSystemPrompt(), request.getUserPrompt(), request.getResponseFormat());
        requestRecorder.completeRequest(saved, response);

        log.info("Gateway request {} completed via {}/{} fallback={} tokens={}/{} cost={}",
                requestId, response.getProvider(), response.getModel(),
                response.getFallbackUsed(), response.getInputTokens(), response.getOutputTokens(),
                response.getEstimatedCost());
        return response;
    }

    @Transactional
    public LlmResponse generateWithPrompt(String taskKey, String workerName, Map<String, String> variables,
                                          LlmRequest baseRequest) {
        Optional<AiPromptVersion> active = promptManager.getActivePrompt(workerName);
        if (active.isEmpty()) {
            throw new AiGatewayException("No active prompt found for worker: " + workerName, null, null, false, null);
        }
        LlmRequest rendered = promptManager.renderPrompt(active.get(), variables, baseRequest);
        rendered.setRequestId(baseRequest.getRequestId() != null ? baseRequest.getRequestId() : UUID.randomUUID().toString());
        return generate(rendered, taskKey, workerName);
    }

    public CompletableFuture<LlmResponse> generateAsync(String taskKey, String systemPrompt, String userPrompt,
                                                        String responseFormat, String workerName) {
        return CompletableFuture.supplyAsync(() -> generate(taskKey, systemPrompt, userPrompt, responseFormat));
    }

    public LlmResponse testModel(Long modelId, String systemPrompt, String userPrompt) {
        com.househunt.model.entity.ai.AiModel model = modelRegistry.findById(modelId)
                .orElseThrow(() -> new AiGatewayException("Model not found: " + modelId, null, null, false, null));
        LlmRequest request = LlmRequest.builder()
                .requestId("test-" + UUID.randomUUID())
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .maxTokens(model.getMaxOutputTokens() != null ? model.getMaxOutputTokens() : 1000)
                .temperature(0.3)
                .responseFormat("text")
                .build();
        String providerName = resolveProviderNameForModel(model);
        LlmProvider provider = providerRegistry.get(providerName);
        long start = System.currentTimeMillis();
        try {
            LlmResponse response = provider.generate(request).get(
                    request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : 60, TimeUnit.SECONDS);
            response.setDurationMs(System.currentTimeMillis() - start);
            response.setProvider(providerName);
            response.setModel(model.getModelIdentifier());
            modelRegistry.recordTest(modelId, true, response.getDurationMs());
            return response;
        } catch (Exception e) {
            modelRegistry.recordTest(modelId, false, null);
            throw new AiGatewayException("Model test failed: " + e.getMessage(), providerName, model.getModelIdentifier(), true, null);
        }
    }

    private String resolveProviderNameForModel(com.househunt.model.entity.ai.AiModel model) {
        return providerRegistry.resolveProviderName(model.getProviderId());
    }
}
