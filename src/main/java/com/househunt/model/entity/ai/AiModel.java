package com.househunt.model.entity.ai;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_ai_models")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "model_identifier", nullable = false, length = 200)
    private String modelIdentifier;

    @Column(name = "api_endpoint", length = 500)
    private String apiEndpoint;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "context_window")
    private Integer contextWindow;

    @Column(name = "max_output_tokens")
    private Integer maxOutputTokens;

    @Column(name = "input_price_per_1m", precision = 12, scale = 6)
    private BigDecimal inputPricePer1m;

    @Column(name = "output_price_per_1m", precision = 12, scale = 6)
    private BigDecimal outputPricePer1m;

    @Column(name = "is_free", nullable = false)
    @Builder.Default
    private Boolean isFree = false;

    @Column(name = "supports_vision", nullable = false)
    @Builder.Default
    private Boolean supportsVision = false;

    @Column(name = "supports_reasoning", nullable = false)
    @Builder.Default
    private Boolean supportsReasoning = false;

    @Column(name = "supports_tools", nullable = false)
    @Builder.Default
    private Boolean supportsTools = false;

    @Column(name = "supports_structured_output", nullable = false)
    @Builder.Default
    private Boolean supportsStructuredOutput = false;

    @Column(name = "supports_streaming", nullable = false)
    @Builder.Default
    private Boolean supportsStreaming = false;

    @Column(name = "supports_embeddings", nullable = false)
    @Builder.Default
    private Boolean supportsEmbeddings = false;

    @Column(name = "is_available", nullable = false)
    @Builder.Default
    private Boolean isAvailable = true;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private Boolean isDefault = false;

    @Column(name = "last_successful_test")
    private LocalDateTime lastSuccessfulTest;

    @Column(name = "average_response_time_ms")
    private Integer averageResponseTimeMs;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
