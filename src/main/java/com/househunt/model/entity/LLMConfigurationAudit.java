package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** Audit trail of LLM/agent configuration changes. */
@Entity
@Table(name = "llm_configuration_audits", indexes = {
        @Index(name = "idx_llm_audit_created", columnList = "created_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LLMConfigurationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action", length = 60)
    private String action;

    @Column(name = "detail", length = 1000)
    private String detail;

    @Column(name = "actor")
    private Long actor;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}