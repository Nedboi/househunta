package com.househunt.dto.ai;

import lombok.*;

/** Agent configuration view. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIAgentDto {
    private Long id;
    private String name;
    private String description;
    private String purpose;
    private String systemInstructions;
    private Double temperature;
    private Integer maxTokens;
    private Boolean enabled;
    private Long primaryProviderId;
    private String modelIdentifier;
    private Long fallbackProviderId;
    private String fallbackModel;
}