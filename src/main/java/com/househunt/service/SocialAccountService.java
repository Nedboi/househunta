package com.househunt.service;

import com.househunt.dto.acquisition.SocialAccountConnectRequest;
import com.househunt.dto.acquisition.SocialAccountDto;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.SocialAccountConnection;
import com.househunt.model.enums.SocialAccountStatus;
import com.househunt.model.enums.SocialPlatform;
import com.househunt.repository.SocialAccountConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Manages authorised social account connections with encrypted tokens. */
@Service
@RequiredArgsConstructor
public class SocialAccountService {

    private final SocialAccountConnectionRepository repository;
    private final com.househunt.service.ai.security.AesEncryptionService encryptionService;

    @Transactional
    public SocialAccountDto connect(SocialAccountConnectRequest req) {
        SocialPlatform provider = SocialPlatform.valueOf(req.getProvider().toUpperCase());
        SocialAccountConnection c = repository.findByProviderAndExternalAccountId(provider, req.getExternalAccountId())
                .orElseGet(() -> SocialAccountConnection.builder()
                        .provider(provider).externalAccountId(req.getExternalAccountId()).build());
        c.setDisplayName(req.getDisplayName());
        if (req.getAccessToken() != null && !req.getAccessToken().isBlank())
            c.setAccessTokenEncrypted(encryptionService.encrypt(req.getAccessToken()));
        if (req.getRefreshToken() != null && !req.getRefreshToken().isBlank())
            c.setRefreshTokenEncrypted(encryptionService.encrypt(req.getRefreshToken()));
        c.setScopes(req.getScopes());
        if (req.getTokenExpiresAt() != null && !req.getTokenExpiresAt().isBlank())
            c.setTokenExpiresAt(LocalDateTime.parse(req.getTokenExpiresAt()));
        c.setStatus(c.getTokenExpiresAt() != null && c.getTokenExpiresAt().isBefore(LocalDateTime.now())
                ? SocialAccountStatus.EXPIRED : SocialAccountStatus.CONNECTED);
        return toDto(repository.save(c));
    }

    @Transactional(readOnly = true)
    public List<SocialAccountDto> list() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SocialAccountDto diagnostics(Long id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found")));
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    private SocialAccountDto toDto(SocialAccountConnection c) {
        return SocialAccountDto.builder()
                .id(c.getId())
                .provider(c.getProvider() != null ? c.getProvider().name() : null)
                .displayName(c.getDisplayName())
                .externalAccountId(c.getExternalAccountId())
                .status(c.getStatus() != null ? c.getStatus().name() : null)
                .tokenExpiresAt(c.getTokenExpiresAt() != null ? c.getTokenExpiresAt().toString() : null)
                .scopes(c.getScopes())
                .hasAccessToken(c.getAccessTokenEncrypted() != null && !c.getAccessTokenEncrypted().isBlank())
                .build();
    }
}