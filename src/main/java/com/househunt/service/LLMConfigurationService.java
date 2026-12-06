package com.househunt.service;

import com.househunt.dto.ai.*;
import com.househunt.exception.ResourceNotFoundException;
import com.househunt.model.entity.*;
import com.househunt.model.enums.LLMProviderStatus;
import com.househunt.model.enums.LLMProviderType;
import com.househunt.repository.*;
import com.househunt.service.ai.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central LLM configuration: providers, agents, secure credential storage,
 * masking, caching, audit and connection testing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LLMConfigurationService {

    private final LLMProviderConfigurationRepository providerRepository;
    private final AIAgentConfigurationRepository agentRepository;
    private final LLMConfigurationAuditRepository auditRepository;
    private final LLMProviderFactory providerFactory;
    private final com.househunt.service.ai.security.AesEncryptionService encryptionService;

    private final Map<Long, LLMProviderConfiguration> cache = new ConcurrentHashMap<>();

    // ---------------- Providers ----------------

    @Transactional(readOnly = true)
    public List<LLMProviderDto> listProviders() {
        return providerRepository.findAll().stream().map(this::toProviderDto).toList();
    }

    @Transactional
    public LLMProviderDto saveProvider(LLMProviderRequest req, Long actor) {
        LLMProviderConfiguration p;
        if (req.getId() != null) {
            p = providerRepository.findById(req.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        } else {
            if (providerRepository.existsByName(req.getName()))
                throw new IllegalArgumentException("Provider name already exists");
            p = new LLMProviderConfiguration();
            p.setName(req.getName());
        }
        p.setProviderType(LLMProviderType.valueOf(req.getProviderType().toUpperCase()));
        p.setApiBaseUrl(req.getApiBaseUrl());
        p.setModelIdentifier(req.getModelIdentifier());
        if (req.getMaxTokens() != null) p.setMaxTokens(req.getMaxTokens());
        if (req.getTemperature() != null) p.setTemperature(req.getTemperature());
        if (req.getTimeoutMs() != null) p.setTimeoutMs(req.getTimeoutMs());
        if (req.getStatus() != null) p.setStatus(LLMProviderStatus.valueOf(req.getStatus().toUpperCase()));
        if (req.getIsDefault() != null) p.setIsDefault(req.getIsDefault());
        if (req.getApiKey() != null && !req.getApiKey().isBlank())
            p.setApiKeyEncrypted(encryptionService.encrypt(req.getApiKey()));
        LLMProviderConfiguration saved = providerRepository.save(p);
        if (saved.getId() != null) cache.remove(saved.getId());
        audit("SAVE_PROVIDER", "Provider " + saved.getName() + " saved", actor);
        return toProviderDto(saved);
    }

    @Transactional
    public void deleteProvider(Long id, Long actor) {
        providerRepository.deleteById(id);
        cache.remove(id);
        audit("DELETE_PROVIDER", "Provider " + id + " deleted", actor);
    }

    @Transactional(readOnly = true)
    public LLMProviderDto testProvider(Long id) {
        LLMProviderConfiguration p = getProvider(id);
        LLMProviderConfiguration decrypted = decryptedCopy(p);
        LlmInvocationRequest req = LlmInvocationRequest.builder().system("You are a test.").prompt("Reply with OK.").maxTokens(16).build();
        try {
            providerFactory.get(p.getProviderType()).chat(decrypted, req);
            p.setStatus(LLMProviderStatus.ACTIVE);
            providerRepository.save(p);
            return toProviderDto(p);
        } catch (Exception e) {
            p.setStatus(LLMProviderStatus.ERROR);
            providerRepository.save(p);
            log.warn("Provider {} test failed: {}", p.getName(), e.getMessage());
            throw new IllegalArgumentException(classifyError(e));
        }
    }

    private String classifyError(Exception e) {
        String m = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (m.contains("401") || m.contains("403") || m.contains("auth")) return "AUTH_FAILED";
        if (m.contains("model")) return "INVALID_MODEL";
        if (m.contains("timeout")) return "TIMEOUT";
        return "UNAVAILABLE";
    }

    // ---------------- Agents ----------------

    @Transactional(readOnly = true)
    public List<AIAgentDto> listAgents() {
        return agentRepository.findAll().stream().map(this::toAgentDto).toList();
    }

    @Transactional
    public AIAgentDto saveAgent(AIAgentDto dto, Long actor) {
        AIAgentConfiguration a;
        if (dto.getId() != null) {
            a = agentRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
        } else {
            if (agentRepository.existsByName(dto.getName()))
                throw new IllegalArgumentException("Agent name already exists");
            a = new AIAgentConfiguration();
            a.setName(dto.getName());
        }
        a.setDescription(dto.getDescription());
        a.setPurpose(dto.getPurpose());
        a.setSystemInstructions(dto.getSystemInstructions());
        if (dto.getTemperature() != null) a.setTemperature(dto.getTemperature());
        if (dto.getMaxTokens() != null) a.setMaxTokens(dto.getMaxTokens());
        if (dto.getEnabled() != null) a.setEnabled(dto.getEnabled());
        a.setPrimaryProviderId(dto.getPrimaryProviderId());
        a.setModelIdentifier(dto.getModelIdentifier());
        a.setFallbackProviderId(dto.getFallbackProviderId());
        a.setFallbackModel(dto.getFallbackModel());
        AIAgentConfiguration saved = agentRepository.save(a);
        audit("SAVE_AGENT", "Agent " + saved.getName() + " saved", actor);
        return toAgentDto(saved);
    }

    @Transactional
    public AIAgentDto assignModel(Long agentId, Long providerId, String model, Long actor) {
        AIAgentConfiguration a = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found"));
        a.setPrimaryProviderId(providerId);
        a.setModelIdentifier(model);
        AIAgentConfiguration saved = agentRepository.save(a);
        audit("ASSIGN_MODEL", "Agent " + a.getName() + " -> provider " + providerId + " model " + model, actor);
        return toAgentDto(saved);
    }

    @Transactional
    public void deleteAgent(Long id, Long actor) {
        agentRepository.deleteById(id);
        audit("DELETE_AGENT", "Agent " + id + " deleted", actor);
    }

    // ---------------- Lookups ----------------

    public LLMProviderConfiguration getProvider(Long id) {
        LLMProviderConfiguration cached = cache.get(id);
        if (cached != null) return cached;
        LLMProviderConfiguration p = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found"));
        cache.put(id, p);
        return p;
    }

    /** Returns a copy whose apiKey field holds the decrypted key (never persisted). */
    public LLMProviderConfiguration decryptedCopy(LLMProviderConfiguration p) {
        LLMProviderConfiguration copy = LLMProviderConfiguration.builder()
                .id(p.getId()).name(p.getName()).providerType(p.getProviderType())
                .apiBaseUrl(p.getApiBaseUrl()).modelIdentifier(p.getModelIdentifier())
                .maxTokens(p.getMaxTokens()).temperature(p.getTemperature()).timeoutMs(p.getTimeoutMs())
                .status(p.getStatus()).isDefault(p.getIsDefault())
                .apiKeyEncrypted(decrypt(p.getApiKeyEncrypted()))
                .build();
        return copy;
    }

    private String decrypt(String enc) {
        if (enc == null || enc.isBlank()) return null;
        try { return encryptionService.decrypt(enc); } catch (Exception e) { return null; }
    }

    private void audit(String action, String detail, Long actor) {
        try {
            auditRepository.save(LLMConfigurationAudit.builder().action(action).detail(detail).actor(actor).build());
        } catch (Exception e) {
            log.debug("Audit failed: {}", e.getMessage());
        }
    }

    private LLMProviderDto toProviderDto(LLMProviderConfiguration p) {
        return LLMProviderDto.builder()
                .id(p.getId()).name(p.getName())
                .providerType(p.getProviderType() != null ? p.getProviderType().name() : null)
                .apiBaseUrl(p.getApiBaseUrl()).modelIdentifier(p.getModelIdentifier())
                .maxTokens(p.getMaxTokens()).temperature(p.getTemperature()).timeoutMs(p.getTimeoutMs())
                .status(p.getStatus() != null ? p.getStatus().name() : null)
                .isDefault(p.getIsDefault())
                .hasApiKey(p.getApiKeyEncrypted() != null && !p.getApiKeyEncrypted().isBlank())
                .build();
    }

    private AIAgentDto toAgentDto(AIAgentConfiguration a) {
        return AIAgentDto.builder()
                .id(a.getId()).name(a.getName()).description(a.getDescription()).purpose(a.getPurpose())
                .systemInstructions(a.getSystemInstructions()).temperature(a.getTemperature())
                .maxTokens(a.getMaxTokens()).enabled(a.getEnabled())
                .primaryProviderId(a.getPrimaryProviderId()).modelIdentifier(a.getModelIdentifier())
                .fallbackProviderId(a.getFallbackProviderId()).fallbackModel(a.getFallbackModel())
                .build();
    }
}