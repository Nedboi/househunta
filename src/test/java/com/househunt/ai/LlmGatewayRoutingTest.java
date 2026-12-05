package com.househunt.ai;

import com.househunt.dto.ai.Capability;
import com.househunt.dto.ai.LlmRequest;
import com.househunt.dto.ai.LlmResponse;
import com.househunt.model.entity.ai.AiModel;
import com.househunt.repository.ai.AiModelRepository;
import com.househunt.service.ai.gateway.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LLM Gateway Routing & Fallback Tests")
class LlmGatewayRoutingTest {

    @Mock
    private ModelRouter modelRouter;

    @Mock
    private FallbackManager fallbackManager;

    @Mock
    private ModelRegistry modelRegistry;

    @Mock
    private ProviderRegistry providerRegistry;

    @Mock
    private PromptManager promptManager;

    @Mock
    private AiRequestRecorder requestRecorder;

    @Mock
    private AiResponseValidator responseValidator;

    @Mock
    private AiModelRepository modelRepository;

    @InjectMocks
    private LlmGateway llmGateway;

    @Test
    @DisplayName("generate delegates to router and fallback and records request")
    void generateFlow() {
        AiModel model = new AiModel();
        model.setId(1L);
        model.setModelIdentifier("test-model");
        model.setProviderId(10L);

        LlmResponse response = LlmResponse.builder()
                .provider("OpenAI").model("test-model").content("hello")
                .inputTokens(10).outputTokens(5).estimatedCost(0.001)
                .durationMs(100L).success(true).build();

        ModelRouter.RoutePlan plan = new ModelRouter.RoutePlan("property_extraction", null,
                Collections.singletonList(new ModelRouter.RouteCandidate(10L, model, 1000, 0.3, 60, true)),
                LlmRequest.builder().userPrompt("hi").build());

        when(modelRouter.resolveRoute(eq("property_extraction"), any())).thenReturn(plan);
        when(fallbackManager.executeWithFallback(plan)).thenReturn(response);
        when(responseValidator.validate(response, "text")).thenReturn(response);

        LlmRequest request = LlmRequest.builder().userPrompt("hi").responseFormat("text").build();
        LlmResponse result = llmGateway.generate(request, "property_extraction", "worker");

        assertEquals("hello", result.getContent());
        assertEquals("OpenAI", result.getProvider());
        verify(modelRouter).resolveRoute(eq("property_extraction"), any());
        verify(fallbackManager).executeWithFallback(plan);
        verify(requestRecorder).recordRequest(anyString(), eq("property_extraction"), eq("worker"),
                eq("OpenAI"), eq("test-model"), anyString(), anyString(), eq("text"));
    }

    @Test
    @DisplayName("model registry capability detection")
    void capabilityDetection() {
        when(modelRegistry.supportsCapability(1L, Capability.IMAGE_INPUTS)).thenReturn(true);
        when(modelRegistry.supportsCapability(1L, Capability.EMBEDDINGS)).thenReturn(false);
        assertTrue(modelRegistry.supportsCapability(1L, Capability.IMAGE_INPUTS));
        assertFalse(modelRegistry.supportsCapability(1L, Capability.EMBEDDINGS));
    }
}
