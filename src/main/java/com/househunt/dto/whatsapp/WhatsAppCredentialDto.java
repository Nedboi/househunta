package com.househunt.dto.whatsapp;

import lombok.*;

/**
 * Admin view of WhatsApp credentials. Secret fields are masked; a masked value
 * means "unchanged" and the stored secret is preserved on save.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppCredentialDto {

    private Boolean whatsappEnabled;

    private String accessToken;
    private String phoneNumberId;
    private String businessAccountId;
    private String verifyToken;
    private String apiVersion;
    private String appSecret;
    private String defaultCountryCode;

    private Boolean accessTokenConfigured;
    private Boolean verifyTokenConfigured;
    private Boolean appSecretConfigured;
}