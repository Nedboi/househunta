package com.househunt.dto.ai;

import lombok.*;

/** Provider-agnostic chat response for the LLM management layer. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LlmInvocationResponse {
    private String content;
    private Integer promptTokens;
    private Integer completionTokens;
    private Long providerId;
    private String model;
    private Long latencyMs;
    private boolean fallback;
}