package com.househunt.model.entity;

import com.househunt.model.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLRestriction("is_deleted = false")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(name = "auth_provider")
    @Builder.Default
    private String authProvider = "LOCAL";

    @Column(name = "provider_id")
    private String providerId;

    @Column(name = "oauth_access_token")
    private String oauthAccessToken;

    @Column(name = "oauth_refresh_token")
    private String oauthRefreshToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private UserRole role = UserRole.TENANT;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "whatsapp_number", length = 20)
    private String whatsappNumber;

    @Column(name = "whatsapp_opt_in")
    @Builder.Default
    private Boolean whatsappOptIn = false;

    @Column(name = "whatsapp_opt_out")
    @Builder.Default
    private Boolean whatsappOptOut = false;

    @Column(name = "property_alerts_enabled")
    @Builder.Default
    private Boolean propertyAlertsEnabled = true;

    // Soft delete fields
    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    // SECURITY FIX SEC-03: Login attempt tracking
    @Column(name = "failed_login_attempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_failed_login_at")
    private LocalDateTime lastFailedLoginAt;

    // Presence tracking for chat UX
    @Column(name = "last_active_at")
    private LocalDateTime lastActiveAt;

    /**
     * Update last active timestamp
     */
    public void updateLastActive() {
        this.lastActiveAt = LocalDateTime.now();
    }

    /**
     * Check if user is online (active within last 5 minutes)
     */
    public boolean isOnline() {
        if (lastActiveAt == null)
            return false;
        return lastActiveAt.isAfter(LocalDateTime.now().minusMinutes(5));
    }
}
