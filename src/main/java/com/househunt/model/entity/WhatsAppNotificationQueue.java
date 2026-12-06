package com.househunt.model.entity;

import com.househunt.model.enums.WhatsAppNotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Durable queue row so pending notifications survive application restarts.
 */
@Entity
@Table(name = "whatsapp_notification_queue", indexes = {
        @Index(name = "idx_wa_queue_status", columnList = "status,available_at")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_wa_queue_event", columnNames = { "event_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppNotificationQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", length = 80)
    private String eventId;

    @Column(name = "recipient_user_id")
    private Long recipientUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", length = 40)
    private WhatsAppNotificationType notificationType;

    @Column(name = "template_name", length = 100)
    private String templateName;

    @Column(name = "message_parameters", columnDefinition = "JSON")
    private String messageParameters;

    @Column(name = "related_property_id")
    private Long relatedPropertyId;

    @Column(name = "related_match_id")
    private Long relatedMatchId;

    @Column(name = "related_inspection_id")
    private Long relatedInspectionId;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    @Column(name = "available_at")
    @Builder.Default
    private LocalDateTime availableAt = LocalDateTime.now();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;
}