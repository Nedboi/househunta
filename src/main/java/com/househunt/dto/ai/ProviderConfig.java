package com.househunt.dto.ai;

import lombok.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderConfig {

    private String baseUrl;
    private String apiEndpoint;
    private String apiKey;
    private String modelIdentifier;
    @Builder.Default
    private Map<String, String> customHeaders = new HashMap<>();
    @Builder.Default
    private Integer requestTimeoutSeconds = 60;
    @Builder.Default
    private Map<String, Object> providerParameters = new HashMap<>();
}
