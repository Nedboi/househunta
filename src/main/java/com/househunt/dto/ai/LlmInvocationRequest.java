package com.househunt.dto.ai;

import lombok.*;

/** Provider-agnostic chat request for the LLM management layer. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LlmInvocationRequest {
    @Builder.Default
    private String system = "";
    private String prompt;
    @Builder.Default
    private Double temperature = 0.7;
    @Builder.Default
    private Integer maxTokens = 1024;
}