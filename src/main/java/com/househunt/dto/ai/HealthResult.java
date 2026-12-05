package com.househunt.dto.ai;

import lombok.*;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HealthResult {

    private String provider;
    private String model;
    private Boolean reachable;
    private String status;
    private Long latencyMs;
    private String errorMessage;
    private Boolean rateLimited;
    private Map<String, Object> details;
}
