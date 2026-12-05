package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_payment_gateway_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentGatewayConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "provider", nullable = false, length = 50)
    @Builder.Default
    private String provider = "flutterwave";

    @Column(name = "secret_key_encrypted", nullable = false, columnDefinition = "TEXT")
    private String secretKeyEncrypted;

    @Column(name = "public_key_encrypted", columnDefinition = "TEXT")
    private String publicKeyEncrypted;

    @Column(name = "encryption_key_encrypted", columnDefinition = "TEXT")
    private String encryptionKeyEncrypted;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = false;

    @Column(name = "is_test_mode", nullable = false)
    @Builder.Default
    private Boolean isTestMode = true;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Helper to check if this config is usable (active and has secret key)
     */
    public boolean isUsable() {
        return isActive != null && isActive && secretKeyEncrypted != null && !secretKeyEncrypted.isBlank();
    }
}
