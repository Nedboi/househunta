package com.househunt.dto.acquisition;

import lombok.*;

/** Request to connect an authorised social account (tokens travel over TLS only). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialAccountConnectRequest {
    private String provider;
    private String displayName;
    private String externalAccountId;
    private String accessToken;
    private String refreshToken;
    private String tokenExpiresAt;
    private String scopes;
}