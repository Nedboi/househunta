package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.*;
import com.househunt.model.entity.ai.AiFallbackRoute;
import com.househunt.model.entity.ai.AiModel;
import com.househunt.model.entity.ai.AiTaskRoute;
import com.househunt.repository.ai.AiFallbackRouteRepository;
import com.househunt.repository.ai.AiTaskRouteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ModelRouter {

    private final AiTaskRouteRepository taskRouteRepository;
    private final AiFallbackRouteRepository fallbackRouteRepository;
    private final ModelRegistry modelRegistry;
    private final ProviderRegistry providerRegistry;

    public ModelRouter(AiTaskRouteRepository taskRouteRepository,
                       AiFallbackRouteRepository fallbackRouteRepository,
                       ModelRegistry modelRegistry,
                       ProviderRegistry providerRegistry) {
        this.taskRouteRepository = taskRouteRepository;
        this.fallbackRouteRepository = fallbackRouteRepository;
        this.modelRegistry = modelRegistry;
        this.providerRegistry = providerRegistry;
    }

    @Transactional(readOnly = true)
    public RoutePlan resolveRoute(String taskKey, LlmRequest request) {
        Optional<AiTaskRoute> routeOpt = taskRouteRepository.findByTaskKey(taskKey);
        if (routeOpt.isEmpty()) {
            throw new AiGatewayException("No task route configured for: " + taskKey, null, null, false, null);
        }
        AiTaskRoute route = routeOpt.get();
        if (!route.getIsActive()) {
            throw new AiGatewayException("Task route is inactive: " + taskKey, null, null, false, null);
        }

        List<RouteCandidate> chain = new ArrayList<>();

        AiModel primaryModel = route.getPrimaryModelId() != null
                ? modelRegistry.findById(route.getPrimaryModelId()).orElse(null) : null;
        if (primaryModel != null && primaryModel.getIsAvailable()) {
            chain.add(new RouteCandidate(route.getPrimaryProviderId(), primaryModel,
                    route.getMaxTokens(), route.getTemperature() != null ? route.getTemperature().doubleValue() : null, route.getTimeoutSeconds(), true));
        }

        AiModel secondaryModel = route.getSecondaryModelId() != null
                ? modelRegistry.findById(route.getSecondaryModelId()).orElse(null) : null;
        if (secondaryModel != null && secondaryModel.getIsAvailable()) {
            chain.add(new RouteCandidate(route.getSecondaryProviderId(), secondaryModel,
                    route.getMaxTokens(), route.getTemperature() != null ? route.getTemperature().doubleValue() : null, route.getTimeoutSeconds(), false));
        }

        List<AiFallbackRoute> fallbacks = fallbackRouteRepository.findByTaskKeyAndIsActiveTrueOrderBySequenceOrderAsc(taskKey);
        for (AiFallbackRoute fr : fallbacks) {
            AiModel fm = modelRegistry.findById(fr.getModelId()).orElse(null);
            if (fm != null && fm.getIsAvailable()) {
                chain.add(new RouteCandidate(fr.getProviderId(), fm,
                        route.getMaxTokens(), route.getTemperature() != null ? route.getTemperature().doubleValue() : null, route.getTimeoutSeconds(), false));
            }
        }

        if (chain.isEmpty()) {
            AiModel def = modelRegistry.getDefaultModel().orElse(null);
            if (def != null && def.getIsAvailable()) {
                chain.add(new RouteCandidate(null, def, route.getMaxTokens(),
                        route.getTemperature() != null ? route.getTemperature().doubleValue() : null,
                        route.getTimeoutSeconds(), false));
            }
        }

        if (chain.isEmpty()) {
            throw new AiGatewayException("No available model for task: " + taskKey, null, null, false, null);
        }

        return new RoutePlan(taskKey, route, chain, request);
    }

    public LlmRequest applyRouteDefaults(LlmRequest request, RouteCandidate candidate) {
        return LlmRequest.builder()
                .systemPrompt(request.getSystemPrompt())
                .messages(request.getMessages())
                .userPrompt(request.getUserPrompt())
                .temperature(candidate.getTemperature() != null ? candidate.getTemperature() : request.getTemperature())
                .maxTokens(candidate.getMaxTokens() != null ? candidate.getMaxTokens() : request.getMaxTokens())
                .topP(request.getTopP())
                .stopSequences(request.getStopSequences())
                .responseFormat(request.getResponseFormat())
                .jsonSchema(request.getJsonSchema())
                .tools(request.getTools())
                .toolChoice(request.getToolChoice())
                .images(request.getImages())
                .reasoning(request.getReasoning())
                .providerParameters(request.getProviderParameters())
                .timeoutSeconds(candidate.getTimeoutSeconds() != null ? candidate.getTimeoutSeconds() : request.getTimeoutSeconds())
                .requestId(request.getRequestId())
                .build();
    }

    public static class RoutePlan {
        private final String taskKey;
        private final AiTaskRoute route;
        private final List<RouteCandidate> chain;
        private final LlmRequest originalRequest;

        public RoutePlan(String taskKey, AiTaskRoute route, List<RouteCandidate> chain, LlmRequest originalRequest) {
            this.taskKey = taskKey;
            this.route = route;
            this.chain = chain;
            this.originalRequest = originalRequest;
        }

        public String getTaskKey() { return taskKey; }
        public AiTaskRoute getRoute() { return route; }
        public List<RouteCandidate> getChain() { return chain; }
        public RouteCandidate getPrimary() { return chain.isEmpty() ? null : chain.get(0); }
        public LlmRequest getOriginalRequest() { return originalRequest; }
    }

    public static class RouteCandidate {
        private final Long providerId;
        private final AiModel model;
        private final Integer maxTokens;
        private final Double temperature;
        private final Integer timeoutSeconds;
        private final boolean primary;

        public RouteCandidate(Long providerId, AiModel model, Integer maxTokens, Double temperature,
                              Integer timeoutSeconds, boolean primary) {
            this.providerId = providerId;
            this.model = model;
            this.maxTokens = maxTokens;
            this.temperature = temperature;
            this.timeoutSeconds = timeoutSeconds;
            this.primary = primary;
        }

        public Long getProviderId() { return providerId; }
        public AiModel getModel() { return model; }
        public Integer getMaxTokens() { return maxTokens; }
        public Double getTemperature() { return temperature; }
        public Integer getTimeoutSeconds() { return timeoutSeconds; }
        public boolean isPrimary() { return primary; }
    }
}
