package com.househunt.model.entity;

import com.househunt.model.enums.WhatsAppDeliveryStatus;
import com.househunt.model.enums.WhatsAppNotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Persisted record of a WhatsApp notification attempt, used for delivery
 * tracking, analytics and admin retry.
 */
@Entity
@Table(name = "whatsapp_notifications", indexes = {
        @Index(name = "idx_wa_notif_recipient", columnList = "recipient_user_id"),
        @Index(name = "idx_wa_notif_status", columnList = "delivery_status"),
        @Index(name = "idx_wa_notif_type", columnList = "notification_type")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_wa_notif_event", columnNames = { "event_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Idempotency key — one notification per unique event. */
    @Column(name = "event_id", length = 80)
    private String eventId;

    @Column(name = "recipient_user_id")
    private Long recipientUserId;

    @Column(name = "recipient_phone", length = 20)
    private String recipientPhone;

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

    @Column(name = "whatsapp_message_id", length = 100)
    private String whatsappMessageId;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", length = 20)
    @Builder.Default
    private WhatsAppDeliveryStatus deliveryStatus = WhatsAppDeliveryStatus.PENDING;

    @Column(name = "retry_count")
    @Builder.Default
    private Integer retryCount = 0;

    @Column(name = "last_error", length = 1000)
    private String lastError;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;
}