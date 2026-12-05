package com.househunt.model.entity.ai;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_ai_task_routes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiTaskRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_key", nullable = false, length = 100, unique = true)
    private String taskKey;

    @Column(name = "task_name", nullable = false, length = 200)
    private String taskName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "primary_provider_id")
    private Long primaryProviderId;

    @Column(name = "primary_model_id")
    private Long primaryModelId;

    @Column(name = "secondary_provider_id")
    private Long secondaryProviderId;

    @Column(name = "secondary_model_id")
    private Long secondaryModelId;

    @Column(name = "fallback_model_id")
    private Long fallbackModelId;

    @Column(name = "max_tokens")
    private Integer maxTokens;

    @Column(name = "temperature", precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "timeout_seconds")
    @Builder.Default
    private Integer timeoutSeconds = 60;

    @Column(name = "max_retries")
    @Builder.Default
    private Integer maxRetries = 2;

    @Column(name = "preferred_response_format", length = 20)
    @Builder.Default
    private String preferredResponseFormat = "text";

    @Column(name = "max_cost_per_task", precision = 12, scale = 6)
    @Builder.Default
    private BigDecimal maxCostPerTask = BigDecimal.ZERO;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
