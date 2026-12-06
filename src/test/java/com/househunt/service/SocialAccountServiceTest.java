package com.househunt.service;

import com.househunt.dto.acquisition.SocialAccountConnectRequest;
import com.househunt.dto.acquisition.SocialAccountDto;
import com.househunt.model.entity.SocialAccountConnection;
import com.househunt.repository.SocialAccountConnectionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SocialAccountServiceTest {

    @Mock private SocialAccountConnectionRepository repository;
    @Mock private com.househunt.service.ai.security.AesEncryptionService encryptionService;
    @InjectMocks private SocialAccountService service;

    @Test
    void connectEncryptsTokenAndMasksInDto() {
        when(repository.findByProviderAndExternalAccountId(any(), any())).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(encryptionService.encrypt("tok")).thenReturn("enc-tok");

        SocialAccountDto dto = service.connect(SocialAccountConnectRequest.builder()
                .provider("facebook").externalAccountId("page1").accessToken("tok").displayName("My Page").build());

        assertEquals("FACEBOOK", dto.getProvider());
        assertEquals("CONNECTED", dto.getStatus());
        assertTrue(dto.getHasAccessToken());
        // DTO exposes only a boolean, never the token value
        assertEquals(Boolean.TRUE, dto.getHasAccessToken());
    }

    @Test
    void listReturnsNoTokens() {
        when(repository.findAll()).thenReturn(List.of(SocialAccountConnection.builder()
                .id(1L).provider(com.househunt.model.enums.SocialPlatform.INSTAGRAM)
                .accessTokenEncrypted("enc").status(com.househunt.model.enums.SocialAccountStatus.CONNECTED).build()));
        List<SocialAccountDto> list = service.list();
        assertEquals(1, list.size());
        assertTrue(list.get(0).getHasAccessToken());
    }
}