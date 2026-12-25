package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Agent retainer payment: one monthly ₦80,000 payment per agent
 * per calendar month, created only once (idempotent by agent+month).
 */
@Entity
@Table(name = "retainer_payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RetainerPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id", nullable = false)
    private Agent agent;

    @Column(name = "month", nullable = false)
    private String month; // YYYY-MM

    @Builder.Default
    @Column(name = "amount", precision = 12, scale = 2)
    private BigDecimal amount = BigDecimal.valueOf(80000);

    @Builder.Default
    private String currency = "NGN";

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "PAID";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
