package com.househunt.service;

import com.househunt.dto.ai.LlmInvocationRequest;
import com.househunt.dto.ai.LlmInvocationResponse;
import com.househunt.model.entity.AIAgentConfiguration;
import com.househunt.model.entity.LLMProviderConfiguration;
import com.househunt.model.enums.LLMProviderType;
import com.househunt.repository.AIAgentConfigurationRepository;
import com.househunt.repository.LLMUsageLogRepository;
import com.househunt.service.ai.LLMProviderAdapter;
import com.househunt.service.ai.LLMProviderFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LLMExecutionServiceTest {

    @Mock private LLMConfigurationService configService;
    @Mock private LLMProviderFactory providerFactory;
    @Mock private AIAgentConfigurationRepository agentRepository;
    @Mock private LLMUsageLogRepository usageLogRepository;
    @InjectMocks private LLMExecutionService service;

    private LLMProviderConfiguration provider(Long id, LLMProviderType type) {
        return LLMProviderConfiguration.builder().id(id).name("p" + id).providerType(type)
                .modelIdentifier("m" + id).apiKeyEncrypted("k").temperature(0.7).maxTokens(100).build();
    }

    private AIAgentConfiguration agent() {
        return AIAgentConfiguration.builder().id(7L).name("Renter Support").enabled(true)
                .primaryProviderId(1L).modelIdentifier("m1").fallbackProviderId(2L).fallbackModel("m2")
                .systemInstructions("sys").temperature(0.5).maxTokens(200).build();
    }

    @Test
    void fallsBackWhenPrimaryTimesOut() {
        when(agentRepository.findById(7L)).thenReturn(Optional.of(agent()));
        when(configService.getProvider(1L)).thenReturn(provider(1L, LLMProviderType.DEEPSEEK));
        when(configService.getProvider(2L)).thenReturn(provider(2L, LLMProviderType.QWEN));
        when(configService.decryptedCopy(any())).thenAnswer(i -> i.getArgument(0));

        LLMProviderAdapter primary = mock(LLMProviderAdapter.class);
        LLMProviderAdapter fallback = mock(LLMProviderAdapter.class);
        when(providerFactory.get(LLMProviderType.DEEPSEEK)).thenReturn(primary);
        when(providerFactory.get(LLMProviderType.QWEN)).thenReturn(fallback);
        when(primary.chat(any(), any())).thenThrow(new RuntimeException("timeout"));
        when(fallback.chat(any(), any())).thenReturn(LlmInvocationResponse.builder().content("ok").providerId(2L).build());

        LlmInvocationResponse r = service.execute(7L, "hi");
        assertEquals("ok", r.getContent());
        assertTrue(r.isFallback());
    }

    @Test
    void doesNotFallbackOnAuthError() {
        when(agentRepository.findById(7L)).thenReturn(Optional.of(agent()));
        when(configService.getProvider(1L)).thenReturn(provider(1L, LLMProviderType.DEEPSEEK));
        when(configService.decryptedCopy(any())).thenAnswer(i -> i.getArgument(0));
        LLMProviderAdapter primary = mock(LLMProviderAdapter.class);
        when(providerFactory.get(LLMProviderType.DEEPSEEK)).thenReturn(primary);
        when(primary.chat(any(), any())).thenThrow(new RuntimeException("401 auth failed"));

        assertThrows(RuntimeException.class, () -> service.execute(7L, "hi"));
        verify(providerFactory, never()).get(LLMProviderType.QWEN);
    }
}