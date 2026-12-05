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
public class CustomOpenAiCompatibleProvider extends OpenAiCompatibleProvider {

    public CustomOpenAiCompatibleProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                                          @org.springframework.beans.factory.annotation.Value("${ai.provider.custom.base-url:}") String baseUrl,
                                          @org.springframework.beans.factory.annotation.Value("${ai.provider.custom.api-endpoint:}") String apiEndpoint,
                                          @org.springframework.beans.factory.annotation.Value("${ai.provider.custom.api-key:}") String apiKey,
                                          @org.springframework.beans.factory.annotation.Value("${ai.provider.custom.model:}") String model,
                                          @org.springframework.beans.factory.annotation.Value("${ai.provider.custom.timeout-seconds:60}") Integer timeout) {
        super("Custom OpenAI-Compatible", ProviderConfig.builder()
                .baseUrl(baseUrl).apiEndpoint(apiEndpoint).apiKey(apiKey).modelIdentifier(model)
                .requestTimeoutSeconds(timeout).build(),
                restTemplateBuilder.setConnectTimeout(Duration.ofSeconds(timeout))
                        .setReadTimeout(Duration.ofSeconds(timeout)).build(), encryptionService);
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES
        );
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.CUSTOM_OPENAI_COMPATIBLE;
    }
}
