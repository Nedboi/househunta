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
public class OpenRouterProvider extends OpenAiCompatibleProvider {

    public OpenRouterProvider(RestTemplateBuilder restTemplateBuilder, AesEncryptionService encryptionService,
                              @org.springframework.beans.factory.annotation.Value("${ai.provider.openrouter.base-url:https://openrouter.ai/api/v1}") String baseUrl,
                              @org.springframework.beans.factory.annotation.Value("${ai.provider.openrouter.api-endpoint:}") String apiEndpoint,
                              @org.springframework.beans.factory.annotation.Value("${ai.provider.openrouter.api-key:}") String apiKey,
                              @org.springframework.beans.factory.annotation.Value("${ai.provider.openrouter.model:openrouter/auto}") String model,
                              @org.springframework.beans.factory.annotation.Value("${ai.provider.openrouter.timeout-seconds:60}") Integer timeout) {
        super("OpenRouter", ProviderConfig.builder()
                .baseUrl(baseUrl).apiEndpoint(apiEndpoint).apiKey(apiKey).modelIdentifier(model)
                .requestTimeoutSeconds(timeout)
                .customHeaders(java.util.Map.of(
                        "HTTP-Referer", "https://househunta.com.ng",
                        "X-Title", "HouseHunta AI Gateway")
                ).build(),
                restTemplateBuilder.setConnectTimeout(Duration.ofSeconds(timeout))
                        .setReadTimeout(Duration.ofSeconds(timeout)).build(), encryptionService);
    }

    @Override
    public Set<Capability> getSupportedCapabilities() {
        return EnumSet.of(
                Capability.TEXT_GENERATION, Capability.SYSTEM_PROMPTS,
                Capability.MULTI_MESSAGE_CONVERSATION, Capability.STRUCTURED_JSON,
                Capability.JSON_SCHEMA_ENFORCEMENT, Capability.TEMPERATURE,
                Capability.MAX_TOKENS, Capability.TOP_P, Capability.STOP_SEQUENCES,
                Capability.IMAGE_INPUTS, Capability.TOOL_CALLING
        );
    }

    @Override
    public ProviderType getProviderType() {
        return ProviderType.OPENROUTER;
    }
}
