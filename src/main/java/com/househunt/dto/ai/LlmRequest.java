package com.househunt.dto.ai;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmRequest {

    @Builder.Default
    private String systemPrompt = "";

    @Builder.Default
    private List<AiMessage> messages = new ArrayList<>();

    @Builder.Default
    private String userPrompt = "";

    @Builder.Default
    private Double temperature = 0.3;

    private Integer maxTokens;

    @Builder.Default
    private Double topP = 1.0;

    @Builder.Default
    private List<String> stopSequences = new ArrayList<>();

    @Builder.Default
    private String responseFormat = "text";

    private String jsonSchema;

    @Builder.Default
    private List<AiTool> tools = new ArrayList<>();

    @Builder.Default
    private String toolChoice = "none";

    @Builder.Default
    private List<AiImage> images = new ArrayList<>();

    private ReasoningConfig reasoning;

    @Builder.Default
    private Map<String, Object> providerParameters = new HashMap<>();

    @Builder.Default
    private Integer timeoutSeconds = 60;

    private String requestId;
}
