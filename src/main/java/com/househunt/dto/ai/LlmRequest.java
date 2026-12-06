package com.househunt.dto.ai;

import lombok.*;

import java.util.List;
import java.util.Map;

/**
 * Provider-agnostic LLM request used by the existing AI gateway.
 * (Restored after a filename collision; do not rename.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LlmRequest {
    private String requestId;
    @Builder.Default
    private String systemPrompt = "";
    @Builder.Default
    private String userPrompt = "";
    @Builder.Default
    private String responseFormat = "text";
    private Integer maxTokens;
    private Double temperature;
    private Double topP;
    private Integer timeoutSeconds;
    private String jsonSchema;
    private String model;
    private String provider;
    private List<String> stopSequences;
    private List<AiMessage> messages;
    private List<AiTool> tools;
    private String toolChoice;
    private List<AiImage> images;
    private ReasoningConfig reasoning;
    private Map<String, Object> providerParameters;
}