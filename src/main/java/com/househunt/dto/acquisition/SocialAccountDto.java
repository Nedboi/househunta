package com.househunt.dto.acquisition;

import lombok.*;

/** Admin-safe view of a connected social account (no tokens). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialAccountDto {
    private Long id;
    private String provider;
    private String displayName;
    private String externalAccountId;
    private String status;
    private String tokenExpiresAt;
    private String scopes;
    private Boolean hasAccessToken;
}