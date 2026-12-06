package com.househunt.dto.ai;

import lombok.*;

/**
 * Provider-agnostic LLM response used by the existing AI gateway.
 * (Restored after a filename collision; do not rename.)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LlmResponse {
    private String requestId;
    private String provider;
    private String model;
    private String content;
    private Integer inputTokens;
    private Integer outputTokens;
    private Double estimatedCost;
    private Boolean fallbackUsed;
    private Long durationMs;
    @Builder.Default
    private Boolean success = true;
    private String error;
    private String finishReason;
}