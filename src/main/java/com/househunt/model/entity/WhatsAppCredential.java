package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Admin-managed WhatsApp Business Cloud credentials (single row).
 * Secrets are stored server-side only and never returned in full.
 */
@Entity
@Table(name = "whatsapp_credentials")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "whatsapp_enabled")
    @Builder.Default
    private Boolean whatsappEnabled = true;

    @Column(name = "access_token", length = 512)
    private String accessToken;

    @Column(name = "phone_number_id", length = 100)
    private String phoneNumberId;

    @Column(name = "business_account_id", length = 100)
    private String businessAccountId;

    @Column(name = "verify_token", length = 200)
    private String verifyToken;

    @Column(name = "api_version", length = 20)
    @Builder.Default
    private String apiVersion = "v18.0";

    @Column(name = "app_secret", length = 512)
    private String appSecret;

    @Column(name = "default_country_code", length = 10)
    @Builder.Default
    private String defaultCountryCode = "234";

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}