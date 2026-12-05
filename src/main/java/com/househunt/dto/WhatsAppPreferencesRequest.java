package com.househunt.dto;

import lombok.Data;

/**
 * DTO for updating WhatsApp notification preferences
 */
@Data
public class WhatsAppPreferencesRequest {

    private String whatsappNumber;

    private Boolean whatsappOptIn;
}