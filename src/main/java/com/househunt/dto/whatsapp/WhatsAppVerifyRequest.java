package com.househunt.dto.whatsapp;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WhatsAppVerifyRequest {
    private String code;
}