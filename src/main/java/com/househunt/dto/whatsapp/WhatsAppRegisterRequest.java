package com.househunt.dto.whatsapp;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppRegisterRequest {
    private String whatsappNumber;
    private String countryCode;
    private String preferredNotificationChannel;
    private Boolean consent;
}