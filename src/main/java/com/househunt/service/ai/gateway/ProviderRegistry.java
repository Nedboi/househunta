package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.ProviderType;
import com.househunt.model.entity.hh.AiProvider;
import com.househunt.repository.hh.AiProviderRepository;
import com.househunt.service.ai.security.AesEncryptionService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;

@Slf4j
@Component
public class ProviderRegistry {

    private final Map<String, LlmProvider> providers = new ConcurrentHashMap<>();
    private final Map<ProviderType, LlmProvider> byType = new ConcurrentHashMap<>();
    private final AesEncryptionService encryptionService;
    private final AiProviderRepository aiProviderRepository;
    private final ListableBeanFactory beanFactory;

    public ProviderRegistry(AesEncryptionService encryptionService,
                            AiProviderRepository aiProviderRepository,
                            ListableBeanFactory beanFactory) {
        this.encryptionService = encryptionService;
        this.aiProviderRepository = aiProviderRepository;
        this.beanFactory = beanFactory;
    }

    @PostConstruct
    public void init() {
        Map<String, LlmProvider> beans = beanFactory.getBeansOfType(LlmProvider.class);
        for (LlmProvider provider : beans.values()) {
            register(provider.getProviderName(), provider);
        }
        log.info("Registered {} AI providers: {}", providers.size(), providers.keySet());
    }

    public void register(String name, LlmProvider provider) {
        providers.put(name.toLowerCase(Locale.ROOT), provider);
        byType.put(provider.getProviderType(), provider);
    }

    public LlmProvider get(String name) {
        LlmProvider provider = providers.get(name.toLowerCase(Locale.ROOT));
        if (provider == null) {
            throw new AiGatewayException("Provider not registered: " + name, name, null, false, null);
        }
        return provider;
    }

    public LlmProvider getByType(ProviderType type) {
        LlmProvider provider = byType.get(type);
        if (provider == null) {
            throw new AiGatewayException("No provider registered for type: " + type, null, null, false, null);
        }
        return provider;
    }

    public boolean isRegistered(String name) {
        return providers.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public Set<String> listProviders() {
        return Collections.unmodifiableSet(providers.keySet());
    }

    public AesEncryptionService getEncryptionService() {
        return encryptionService;
    }

    public ProviderType resolveProviderType(String providerType) {
        try {
            return ProviderType.valueOf(providerType.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ProviderType.CUSTOM_OPENAI_COMPATIBLE;
        }
    }

    public String resolveProviderName(Long providerDbId) {
        if (providerDbId == null) return "OpenAI";
        Optional<AiProvider> p = aiProviderRepository.findById(providerDbId);
        return p.map(AiProvider::getName).orElse("OpenAI");
    }
}
