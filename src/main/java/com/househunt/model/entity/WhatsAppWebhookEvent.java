package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Raw inbound webhook event, stored for idempotency (Meta retries are ignored).
 */
@Entity
@Table(name = "whatsapp_webhook_events", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wa_webhook_event", columnNames = { "event_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppWebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", length = 120)
    private String eventId;

    @Column(name = "event_type", length = 40)
    private String eventType;

    @Column(name = "payload", columnDefinition = "JSON")
    private String payload;

    @Column(name = "processed")
    @Builder.Default
    private Boolean processed = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}