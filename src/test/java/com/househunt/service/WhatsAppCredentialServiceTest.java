package com.househunt.service;

import com.househunt.config.WhatsAppConfig;
import com.househunt.dto.whatsapp.WhatsAppCredentialDto;
import com.househunt.model.entity.WhatsAppCredential;
import com.househunt.repository.WhatsAppCredentialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WhatsAppCredentialServiceTest {

    @Mock private WhatsAppCredentialRepository credentialRepository;
    @Mock private WhatsAppConfig whatsAppConfig;

    @InjectMocks private WhatsAppCredentialService service;

    private WhatsAppCredential row(String token) {
        return WhatsAppCredential.builder().id(1L).whatsappEnabled(true)
                .accessToken(token).phoneNumberId("PN123").verifyToken("VERIFY")
                .apiVersion("v18.0").appSecret("SECRET").defaultCountryCode("234").build();
    }

    @Test
    void masksSecretsInDto() {
        when(credentialRepository.findTop1ByOrderByIdAsc()).thenReturn(Optional.of(row("1234567890abcdef")));
        WhatsAppCredentialDto dto = service.toDto();
        assertTrue(dto.getAccessToken().endsWith("cdef"));
        assertTrue(dto.getAccessToken().startsWith("****"));
        assertTrue(dto.getAccessTokenConfigured());
        assertNotEquals("1234567890abcdef", dto.getAccessToken());
    }

    @Test
    void preservesSecretWhenMaskedValueSubmitted() {
        when(credentialRepository.findTop1ByOrderByIdAsc()).thenReturn(Optional.of(row("1234567890abcdef")));
        WhatsAppCredentialDto in = WhatsAppCredentialDto.builder().accessToken("****cdef").phoneNumberId("PN999").build();
        service.save(in);
        assertEquals("1234567890abcdef", service.accessToken());
        assertEquals("PN999", service.phoneNumberId());
    }

    @Test
    void fallsBackToEnvWhenDbEmpty() {
        when(credentialRepository.findTop1ByOrderByIdAsc()).thenReturn(Optional.empty());
        when(whatsAppConfig.getAccessToken()).thenReturn("env-token");
        assertEquals("env-token", service.accessToken());
    }
}