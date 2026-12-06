package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A user's WhatsApp contact profile and consent record. One per user.
 */
@Entity
@Table(name = "whatsapp_contacts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_wa_contacts_user", columnNames = { "user_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "whatsapp_number", length = 20)
    private String whatsappNumber;

    @Column(name = "whatsapp_verified")
    @Builder.Default
    private Boolean whatsappVerified = false;

    @Column(name = "whatsapp_notifications_enabled")
    @Builder.Default
    private Boolean whatsappNotificationsEnabled = true;

    @Column(name = "whatsapp_consent_date")
    private LocalDateTime whatsappConsentDate;

    @Column(name = "whatsapp_consent_status", length = 20)
    @Builder.Default
    private String whatsappConsentStatus = "PENDING";

    @Column(name = "preferred_notification_channel", length = 20)
    @Builder.Default
    private String preferredNotificationChannel = "WHATSAPP";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}