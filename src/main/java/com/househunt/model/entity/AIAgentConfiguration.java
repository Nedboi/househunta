package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** A configurable AI agent bound to a primary (and optional fallback) provider. */
@Entity
@Table(name = "ai_agent_configurations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIAgentConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "purpose", length = 200)
    private String purpose;

    @Column(name = "system_instructions", columnDefinition = "TEXT")
    private String systemInstructions;

    @Column(name = "temperature")
    @Builder.Default
    private Double temperature = 0.7;

    @Column(name = "max_tokens")
    @Builder.Default
    private Integer maxTokens = 1024;

    @Column(name = "enabled")
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "primary_provider_id")
    private Long primaryProviderId;

    @Column(name = "model_identifier", length = 200)
    private String modelIdentifier;

    @Column(name = "fallback_provider_id")
    private Long fallbackProviderId;

    @Column(name = "fallback_model", length = 200)
    private String fallbackModel;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}