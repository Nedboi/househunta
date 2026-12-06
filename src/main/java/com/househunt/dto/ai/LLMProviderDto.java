package com.househunt.dto.ai;

import lombok.*;

/** Admin-safe provider view (API key masked). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMProviderDto {
    private Long id;
    private String name;
    private String providerType;
    private String apiBaseUrl;
    private String modelIdentifier;
    private Integer maxTokens;
    private Double temperature;
    private Integer timeoutMs;
    private String status;
    private Boolean isDefault;
    private Boolean hasApiKey;
}