package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Per-request usage/telemetry for LLM calls. */
@Entity
@Table(name = "llm_usage_logs", indexes = {
        @Index(name = "idx_llm_usage_provider", columnList = "provider_id"),
        @Index(name = "idx_llm_usage_agent", columnList = "agent_id"),
        @Index(name = "idx_llm_usage_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMUsageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agent_id")
    private Long agentId;

    @Column(name = "provider_id")
    private Long providerId;

    @Column(name = "model", length = 200)
    private String model;

    @Column(name = "prompt_tokens")
    private Integer promptTokens;

    @Column(name = "completion_tokens")
    private Integer completionTokens;

    @Column(name = "latency_ms")
    private Long latencyMs;

    @Column(name = "success")
    private Boolean success;

    @Column(name = "fallback")
    @Builder.Default
    private Boolean fallback = false;

    @Column(name = "error", length = 1000)
    private String error;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}