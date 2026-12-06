package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Per-user notification preferences (all categories default to enabled except
 * marketing-style recommendations, which respect consent).
 */
@Entity
@Table(name = "user_notification_preferences", uniqueConstraints = {
        @UniqueConstraint(name = "uk_notif_pref_user", columnNames = { "user_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "whatsapp_enabled")
    @Builder.Default
    private Boolean whatsappEnabled = true;

    @Column(name = "new_match")
    @Builder.Default
    private Boolean newMatch = true;

    @Column(name = "new_enquiry")
    @Builder.Default
    private Boolean newEnquiry = true;

    @Column(name = "new_message")
    @Builder.Default
    private Boolean newMessage = true;

    @Column(name = "inspection")
    @Builder.Default
    private Boolean inspection = true;

    @Column(name = "property_recommendation")
    @Builder.Default
    private Boolean propertyRecommendation = false;

    @Column(name = "account_security")
    @Builder.Default
    private Boolean accountSecurity = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}