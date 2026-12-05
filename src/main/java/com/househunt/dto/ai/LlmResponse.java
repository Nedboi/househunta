package com.househunt.dto.ai;

import lombok.*;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmResponse {

    private String content;
    private String provider;
    private String model;
    private Integer inputTokens;
    private Integer outputTokens;
    private Double estimatedCost;
    private Long durationMs;
    private String requestId;
    @Builder.Default
    private Boolean success = true;
    private String error;
    @Builder.Default
    private Boolean fallbackUsed = false;
    private String finishReason;
    private Map<String, Object> rawResponse;
}
