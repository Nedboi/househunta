package com.househunt.service;

import com.househunt.config.WhatsAppConfig;
import com.househunt.dto.whatsapp.WhatsAppCredentialDto;
import com.househunt.model.entity.WhatsAppCredential;
import com.househunt.repository.WhatsAppCredentialRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Runtime WhatsApp credential store. Admin-set values (DB) override the
 * environment configuration; secrets are never returned in full.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppCredentialService {

    private final WhatsAppCredentialRepository credentialRepository;
    private final WhatsAppConfig whatsAppConfig;

    @Value("${whatsapp.default-country-code:234}")
    private String envCountryCode;

    @PostConstruct
    @Transactional
    public void ensureRow() {
        if (credentialRepository.findTop1ByOrderByIdAsc().isEmpty()) {
            credentialRepository.save(WhatsAppCredential.builder()
                    .whatsappEnabled(true)
                    .apiVersion(whatsAppConfig.getApiVersion() != null ? whatsAppConfig.getApiVersion() : "v18.0")
                    .defaultCountryCode(envCountryCode)
                    .updatedAt(LocalDateTime.now())
                    .build());
            log.info("Created default WhatsApp credential row");
        }
    }

    private WhatsAppCredential row() {
        return credentialRepository.findTop1ByOrderByIdAsc().orElse(null);
    }

    public boolean enabled() {
        WhatsAppCredential r = row();
        return r == null || !Boolean.FALSE.equals(r.getWhatsappEnabled());
    }

    public String accessToken() {
        WhatsAppCredential r = row();
        if (r != null && has(r.getAccessToken())) return r.getAccessToken();
        return whatsAppConfig.getAccessToken();
    }

    public String phoneNumberId() {
        WhatsAppCredential r = row();
        if (r != null && has(r.getPhoneNumberId())) return r.getPhoneNumberId();
        return whatsAppConfig.getPhoneNumberId();
    }

    public String businessAccountId() {
        WhatsAppCredential r = row();
        return r != null ? r.getBusinessAccountId() : null;
    }

    public String verifyToken() {
        WhatsAppCredential r = row();
        if (r != null && has(r.getVerifyToken())) return r.getVerifyToken();
        return whatsAppConfig.getVerifyToken();
    }

    public String apiVersion() {
        WhatsAppCredential r = row();
        if (r != null && has(r.getApiVersion())) return r.getApiVersion();
        return whatsAppConfig.getApiVersion() != null ? whatsAppConfig.getApiVersion() : "v18.0";
    }

    public String appSecret() {
        WhatsAppCredential r = row();
        return r != null ? r.getAppSecret() : null;
    }

    public String defaultCountryCode() {
        WhatsAppCredential r = row();
        if (r != null && has(r.getDefaultCountryCode())) return r.getDefaultCountryCode();
        return envCountryCode;
    }

    @Transactional(readOnly = true)
    public WhatsAppCredentialDto toDto() {
        WhatsAppCredential r = row();
        if (r == null)
            return WhatsAppCredentialDto.builder().whatsappEnabled(true).apiVersion("v18.0").defaultCountryCode(envCountryCode).build();
        return WhatsAppCredentialDto.builder()
                .whatsappEnabled(r.getWhatsappEnabled())
                .accessToken(mask(r.getAccessToken()))
                .phoneNumberId(r.getPhoneNumberId())
                .businessAccountId(r.getBusinessAccountId())
                .verifyToken(mask(r.getVerifyToken()))
                .apiVersion(r.getApiVersion())
                .appSecret(mask(r.getAppSecret()))
                .defaultCountryCode(r.getDefaultCountryCode())
                .accessTokenConfigured(has(r.getAccessToken()))
                .verifyTokenConfigured(has(r.getVerifyToken()))
                .appSecretConfigured(has(r.getAppSecret()))
                .build();
    }

    @Transactional
    public WhatsAppCredentialDto save(WhatsAppCredentialDto dto) {
        WhatsAppCredential r = row();
        if (r == null) {
            r = WhatsAppCredential.builder().updatedAt(LocalDateTime.now()).build();
        }
        if (dto.getWhatsappEnabled() != null) r.setWhatsappEnabled(dto.getWhatsappEnabled());
        if (dto.getPhoneNumberId() != null) r.setPhoneNumberId(dto.getPhoneNumberId());
        if (dto.getBusinessAccountId() != null) r.setBusinessAccountId(dto.getBusinessAccountId());
        if (dto.getApiVersion() != null && !dto.getApiVersion().isBlank()) r.setApiVersion(dto.getApiVersion());
        if (dto.getDefaultCountryCode() != null && !dto.getDefaultCountryCode().isBlank())
            r.setDefaultCountryCode(dto.getDefaultCountryCode());
        r.setAccessToken(mergeSecret(r.getAccessToken(), dto.getAccessToken()));
        r.setVerifyToken(mergeSecret(r.getVerifyToken(), dto.getVerifyToken()));
        r.setAppSecret(mergeSecret(r.getAppSecret(), dto.getAppSecret()));
        r.setUpdatedAt(LocalDateTime.now());
        credentialRepository.save(r);
        return toDto();
    }

    /** Keep the stored secret when the incoming value is blank or the masked placeholder. */
    private String mergeSecret(String existing, String incoming) {
        if (incoming == null || incoming.isBlank()) return existing;
        if (incoming.contains("****")) return existing;
        return incoming;
    }

    private boolean has(String s) {
        return s != null && !s.isBlank();
    }

    private String mask(String s) {
        if (!has(s)) return null;
        if (s.length() <= 4) return "****";
        return "****" + s.substring(s.length() - 4);
    }
}