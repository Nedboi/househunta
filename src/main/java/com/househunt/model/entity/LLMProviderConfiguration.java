package com.househunt.model.entity;

import com.househunt.model.enums.LLMProviderStatus;
import com.househunt.model.enums.LLMProviderType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** Admin-configured LLM provider. API keys are stored encrypted. */
@Entity
@Table(name = "llm_provider_configurations", indexes = {
        @Index(name = "idx_llm_provider_type", columnList = "provider_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMProviderConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 30)
    private LLMProviderType providerType;

    @Column(name = "api_key_encrypted", length = 1000)
    private String apiKeyEncrypted;

    @Column(name = "api_base_url", length = 500)
    private String apiBaseUrl;

    @Column(name = "model_identifier", length = 200)
    private String modelIdentifier;

    @Column(name = "max_tokens")
    @Builder.Default
    private Integer maxTokens = 1024;

    @Column(name = "temperature")
    @Builder.Default
    private Double temperature = 0.7;

    @Column(name = "timeout_ms")
    @Builder.Default
    private Integer timeoutMs = 30000;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private LLMProviderStatus status = LLMProviderStatus.ACTIVE;

    @Column(name = "is_default")
    @Builder.Default
    private Boolean isDefault = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}