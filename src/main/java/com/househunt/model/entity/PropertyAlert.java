package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Entity for tracking property alerts sent to tenants
 * When a landlord posts a new property, matching tenants receive an alert
 */
@Entity
@Table(name = "property_alerts", indexes = {
        @Index(name = "idx_alerts_tenant_unread", columnList = "tenant_id, is_read, created_at DESC"),
        @Index(name = "idx_alerts_property", columnList = "property_id"),
        @Index(name = "idx_alerts_sent", columnList = "is_sent, sent_at")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "property_id", nullable = false)
    private Long propertyId;

    @Column(name = "alert_type", nullable = false, length = 50)
    @Builder.Default
    private String alertType = "NEW_PROPERTY";

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "is_sent", nullable = false)
    @Builder.Default
    private Boolean isSent = false;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "notified_via", length = 100)
    @Builder.Default
    private String notifiedVia = "IN_APP";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Mark this alert as read
     */
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }

    /**
     * Mark this alert as sent
     */
    public void markAsSent() {
        this.isSent = true;
        this.sentAt = LocalDateTime.now();
    }
}