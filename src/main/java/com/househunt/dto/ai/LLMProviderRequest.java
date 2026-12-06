package com.househunt.dto.ai;

import lombok.*;

/** Create/update a provider. apiKey is write-only. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMProviderRequest {
    private Long id;
    private String name;
    private String providerType;
    private String apiKey;
    private String apiBaseUrl;
    private String modelIdentifier;
    private Integer maxTokens;
    private Double temperature;
    private Integer timeoutMs;
    private String status;
    private Boolean isDefault;
}