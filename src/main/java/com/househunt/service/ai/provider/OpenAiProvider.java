package com.househunt.service.ai.provider;

import com.househunt.dto.ai.*;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Set;

@Slf4j
@Component
@Primary
public class OpenAiProvider extends OpenAiCompatibleProvider {

    public OpenAiProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.openai.base-url:https://api.openai.com/v1}") String baseUrl,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.openai.api-endpoint:}") String apiEndpoint,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.openai.api-key:}") String apiKey,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.openai.model:gpt-4o-mini}") String model,
                          @org.springframework.beans.factory.annotation.Value("${ai.provider.openai.timeout-seconds:60}") Integer timeout) {
        super("OpenAI", ProviderConfig.builder()
                .baseUrl(baseUrl).apiEndpoint(apiEndpoint).apiKey(apiKey).modelIdentifier(model)
                .requestTimeoutSeconds(timeout).build(),
                restTemplateBuilder.setConnectTimeout(Duration.ofSeconds(timeout))
                        .setReadTimeout(Duration.ofSeconds(timeout)).build(), encryptionService);
        Set<Capability> caps = java.util.EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.JSON_SCHEMA_ENFORCEMENT, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES,
                Capability.IMAGE_INPUTS, Capability.TOOL_CALLING
        );
        // capabilities set via reflection-free field assignment not possible; rely on getSupportedCapabilities override below
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return java.util.EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.JSON_SCHEMA_ENFORCEMENT, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES,
                Capability.IMAGE_INPUTS, Capability.TOOL_CALLING
        );
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.OPENAI_COMPATIBLE;
    }
}
