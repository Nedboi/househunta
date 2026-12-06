package com.househunt.model.entity;

import com.househunt.model.enums.SocialAccountStatus;
import com.househunt.model.enums.SocialPlatform;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * An authorised social account connection. Access/refresh tokens are stored
 * encrypted and never returned to the frontend.
 */
@Entity
@Table(name = "social_account_connections", indexes = {
        @Index(name = "idx_social_account_provider", columnList = "provider")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_social_account_provider_external",
                columnNames = { "provider", "external_account_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialAccountConnection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", length = 20, nullable = false)
    private SocialPlatform provider;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "external_account_id", length = 200)
    private String externalAccountId;

    @Column(name = "access_token_encrypted", length = 1000)
    private String accessTokenEncrypted;

    @Column(name = "refresh_token_encrypted", length = 1000)
    private String refreshTokenEncrypted;

    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;

    @Column(name = "scopes", length = 1000)
    private String scopes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    @Builder.Default
    private SocialAccountStatus status = SocialAccountStatus.CONNECTED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}