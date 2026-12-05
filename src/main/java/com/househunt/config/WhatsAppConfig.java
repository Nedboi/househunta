package com.househunt.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for WhatsApp Cloud API
 */
@Configuration
@ConfigurationProperties(prefix = "whatsapp")
@Data
public class WhatsAppConfig {

    private String apiVersion;

    private String phoneNumberId;

    private String accessToken;

    private String businessPhoneNumber;

    private String verifyToken;

    public String getApiVersion() {
        return apiVersion;
    }

    public String getPhoneNumberId() {
        return phoneNumberId;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getVerifyToken() {
        return verifyToken;
    }
}