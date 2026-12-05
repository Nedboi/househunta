package com.househunt.model.entity.ai;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_ai_model_health")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiModelHealth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(name = "provider_name", length = 100)
    private String providerName;

    @Column(name = "model_identifier", length = 200)
    private String modelIdentifier;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "UNKNOWN";

    @Column(name = "is_reachable", nullable = false)
    @Builder.Default
    private Boolean isReachable = false;

    @Column(name = "average_latency_ms")
    private Integer averageLatencyMs;

    @Column(name = "last_successful_request")
    private LocalDateTime lastSuccessfulRequest;

    @Column(name = "last_error")
    private LocalDateTime lastError;

    @Column(name = "recent_error_count")
    @Builder.Default
    private Integer recentErrorCount = 0;

    @Column(name = "rate_limited", nullable = false)
    @Builder.Default
    private Boolean rateLimited = false;

    @Column(name = "rate_limit_reset")
    private LocalDateTime rateLimitReset;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "check_source", length = 100)
    private String checkSource;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
}
