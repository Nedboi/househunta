package com.househunt.model.entity.ai;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_ai_usage_limits")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiUsageLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scope_type", nullable = false, length = 30)
    private String scopeType;

    @Column(name = "scope_key", nullable = false, length = 200)
    private String scopeKey;

    @Column(name = "daily_token_limit")
    private Long dailyTokenLimit;

    @Column(name = "monthly_token_limit")
    private Long monthlyTokenLimit;

    @Column(name = "max_spend_decimal", precision = 12, scale = 6)
    private BigDecimal maxSpendDecimal;

    @Column(name = "max_spend_currency", length = 10)
    @Builder.Default
    private String maxSpendCurrency = "USD";

    @Column(name = "current_spend_decimal", precision = 12, scale = 6)
    @Builder.Default
    private BigDecimal currentSpendDecimal = BigDecimal.ZERO;

    @Column(name = "alert_threshold_percent")
    @Builder.Default
    private Integer alertThresholdPercent = 80;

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
