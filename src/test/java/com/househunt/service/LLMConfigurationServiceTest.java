package com.househunt.service;

import com.househunt.dto.ai.LLMProviderDto;
import com.househunt.dto.ai.LLMProviderRequest;
import com.househunt.model.entity.LLMProviderConfiguration;
import com.househunt.model.enums.LLMProviderType;
import com.househunt.repository.AIAgentConfigurationRepository;
import com.househunt.repository.LLMConfigurationAuditRepository;
import com.househunt.repository.LLMProviderConfigurationRepository;
import com.househunt.service.ai.LLMProviderFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class LLMConfigurationServiceTest {

    @Mock private LLMProviderConfigurationRepository providerRepository;
    @Mock private AIAgentConfigurationRepository agentRepository;
    @Mock private LLMConfigurationAuditRepository auditRepository;
    @Mock private LLMProviderFactory providerFactory;
    @Mock private com.househunt.service.ai.security.AesEncryptionService encryptionService;
    @InjectMocks private LLMConfigurationService service;

    @Test
    void saveProviderEncryptsKeyAndMasksDto() {
        when(providerRepository.existsByName("DeepSeek")).thenReturn(false);
        when(providerRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(encryptionService.encrypt("sk-secret")).thenReturn("enc-sk");

        LLMProviderDto dto = service.saveProvider(LLMProviderRequest.builder()
                .name("DeepSeek").providerType("DEEPSEEK").apiKey("sk-secret")
                .modelIdentifier("deepseek-chat").apiBaseUrl("https://api.deepseek.com/v1").build(), 1L);

        assertEquals("DEEPSEEK", dto.getProviderType());
        assertTrue(dto.getHasApiKey());
        assertFalse(dto.toString().contains("sk-secret"));
    }

    @Test
    void listMasksKeys() {
        when(providerRepository.findAll()).thenReturn(List.of(LLMProviderConfiguration.builder()
                .id(1L).name("X").providerType(LLMProviderType.OPENAI).apiKeyEncrypted("enc").build()));
        var list = service.listProviders();
        assertTrue(list.get(0).getHasApiKey());
    }
}