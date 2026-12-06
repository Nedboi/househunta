package com.househunt.service.ai;

import com.househunt.model.enums.LLMProviderType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Resolves the adapter for a provider type. */
@Component
@RequiredArgsConstructor
public class LLMProviderFactory {

    private final OpenAiCompatibleAdapter openAiCompatibleAdapter;
    private final GeminiAdapter geminiAdapter;
    private final AnthropicAdapter anthropicAdapter;

    public LLMProviderAdapter get(LLMProviderType type) {
        return switch (type) {
            case OPENAI, DEEPSEEK, QWEN, CUSTOM_OPENAI -> openAiCompatibleAdapter;
            case GEMINI -> geminiAdapter;
            case ANTHROPIC -> anthropicAdapter;
        };
    }
}