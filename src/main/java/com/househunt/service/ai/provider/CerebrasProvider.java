package com.househunt.service.ai.provider;

import com.househunt.dto.ai.*;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;

@Slf4j
@Component
public class CerebrasProvider extends OpenAiCompatibleProvider {

    public CerebrasProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                            @org.springframework.beans.factory.annotation.Value("${ai.provider.cerebras.base-url:https://api.cerebras.ai/v1}") String baseUrl,
                            @org.springframework.beans.factory.annotation.Value("${ai.provider.cerebras.api-endpoint:}") String apiEndpoint,
                            @org.springframework.beans.factory.annotation.Value("${ai.provider.cerebras.api-key:}") String apiKey,
                            @org.springframework.beans.factory.annotation.Value("${ai.provider.cerebras.model:llama3.1-8b}") String model,
                            @org.springframework.beans.factory.annotation.Value("${ai.provider.cerebras.timeout-seconds:60}") Integer timeout) {
        super("Cerebras", ProviderConfig.builder()
                .baseUrl(baseUrl).apiEndpoint(apiEndpoint).apiKey(apiKey).modelIdentifier(model)
                .requestTimeoutSeconds(timeout).build(),
                restTemplateBuilder.setConnectTimeout(Duration.ofSeconds(timeout))
                        .setReadTimeout(Duration.ofSeconds(timeout)).build(), encryptionService);
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.TEMPERATURE, Capability.MAX_TOKENS, Capability.TOP_P,
                Capability.STOP_SEQUENCES, Capability.REASONING
        );
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.CEREBRAS;
    }
}
