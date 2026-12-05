package com.househunt.service.ai.gateway;

import com.househunt.dto.ai.Capability;
import com.househunt.model.entity.ai.AiModel;
import com.househunt.repository.ai.AiModelCapabilityRepository;
import com.househunt.repository.ai.AiModelRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ModelRegistry {

    private final AiModelRepository modelRepository;
    private final AiModelCapabilityRepository capabilityRepository;
    private final Map<Long, Set<Capability>> capabilityCache = new ConcurrentHashMap<>();

    public ModelRegistry(AiModelRepository modelRepository, AiModelCapabilityRepository capabilityRepository) {
        this.modelRepository = modelRepository;
        this.capabilityRepository = capabilityRepository;
    }

    @Transactional(readOnly = true)
    public Optional<AiModel> findById(Long id) {
        return modelRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<AiModel> findByModelIdentifier(String modelIdentifier) {
        return modelRepository.findByModelIdentifier(modelIdentifier);
    }

    @Transactional(readOnly = true)
    public List<AiModel> listAvailableModels() {
        return modelRepository.findByIsAvailableTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<AiModel> listModelsByProvider(Long providerId) {
        return modelRepository.findByProviderIdAndIsAvailableTrueOrderByNameAsc(providerId);
    }

    @Transactional(readOnly = true)
    public Optional<AiModel> getDefaultModel() {
        List<AiModel> defaults = modelRepository.findByIsDefaultTrue();
        return defaults.isEmpty() ? Optional.empty() : Optional.of(defaults.get(0));
    }

    @Transactional
    public AiModel registerModel(AiModel model, List<Capability> capabilities) {
        if (model.getIsDefault() != null && model.getIsDefault()) {
            modelRepository.findByIsDefaultTrue().forEach(m -> {
                m.setIsDefault(false);
                modelRepository.save(m);
            });
        }
        AiModel saved = modelRepository.save(model);
        if (capabilities != null) {
            for (Capability cap : capabilities) {
                capabilityRepository.save(com.househunt.model.entity.ai.AiModelCapability.builder()
                        .modelId(saved.getId()).capability(cap.name()).enabled(true).build());
            }
        }
        capabilityCache.remove(saved.getId());
        log.info("Registered model {} ({})", saved.getName(), saved.getModelIdentifier());
        return saved;
    }

    @Transactional
    public AiModel updateModel(Long id, AiModel updates, List<Capability> capabilities) {
        AiModel model = modelRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Model not found: " + id, null, null, false, null));
        if (updates.getName() != null) model.setName(updates.getName());
        if (updates.getModelIdentifier() != null) model.setModelIdentifier(updates.getModelIdentifier());
        if (updates.getApiEndpoint() != null) model.setApiEndpoint(updates.getApiEndpoint());
        if (updates.getDescription() != null) model.setDescription(updates.getDescription());
        if (updates.getContextWindow() != null) model.setContextWindow(updates.getContextWindow());
        if (updates.getMaxOutputTokens() != null) model.setMaxOutputTokens(updates.getMaxOutputTokens());
        if (updates.getInputPricePer1m() != null) model.setInputPricePer1m(updates.getInputPricePer1m());
        if (updates.getOutputPricePer1m() != null) model.setOutputPricePer1m(updates.getOutputPricePer1m());
        if (updates.getIsFree() != null) model.setIsFree(updates.getIsFree());
        if (updates.getSupportsVision() != null) model.setSupportsVision(updates.getSupportsVision());
        if (updates.getSupportsReasoning() != null) model.setSupportsReasoning(updates.getSupportsReasoning());
        if (updates.getSupportsTools() != null) model.setSupportsTools(updates.getSupportsTools());
        if (updates.getSupportsStructuredOutput() != null) model.setSupportsStructuredOutput(updates.getSupportsStructuredOutput());
        if (updates.getSupportsStreaming() != null) model.setSupportsStreaming(updates.getSupportsStreaming());
        if (updates.getSupportsEmbeddings() != null) model.setSupportsEmbeddings(updates.getSupportsEmbeddings());
        if (updates.getIsAvailable() != null) model.setIsAvailable(updates.getIsAvailable());
        if (updates.getIsDefault() != null && updates.getIsDefault()) {
            modelRepository.findByIsDefaultTrue().forEach(m -> {
                m.setIsDefault(false);
                modelRepository.save(m);
            });
        }
        AiModel saved = modelRepository.save(model);
        if (capabilities != null) {
            capabilityRepository.deleteByModelId(id);
            for (Capability cap : capabilities) {
                capabilityRepository.save(com.househunt.model.entity.ai.AiModelCapability.builder()
                        .modelId(saved.getId()).capability(cap.name()).enabled(true).build());
            }
        }
        capabilityCache.remove(id);
        return saved;
    }

    @Transactional
    public void deleteModel(Long id) {
        modelRepository.deleteById(id);
        capabilityCache.remove(id);
    }

    @Transactional
    public void setDefaultModel(Long id) {
        modelRepository.findByIsDefaultTrue().forEach(m -> {
            m.setIsDefault(false);
            modelRepository.save(m);
        });
        AiModel model = modelRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Model not found: " + id, null, null, false, null));
        model.setIsDefault(true);
        modelRepository.save(model);
    }

    @Transactional(readOnly = true)
    public boolean supportsCapability(Long modelId, Capability capability) {
        return capabilityCache.computeIfAbsent(modelId, mid -> {
            List<com.househunt.model.entity.ai.AiModelCapability> caps = capabilityRepository.findByModelIdAndEnabledTrue(mid);
            Set<Capability> set = new HashSet<>();
            for (com.househunt.model.entity.ai.AiModelCapability c : caps) {
                try { set.add(Capability.valueOf(c.getCapability())); }
                catch (IllegalArgumentException ignored) {}
            }
            return set;
        }).contains(capability);
    }

    @Transactional(readOnly = true)
    public void recordTest(Long modelId, boolean success, Long responseTimeMs) {
        modelRepository.findById(modelId).ifPresent(m -> {
            m.setLastSuccessfulTest(success ? java.time.LocalDateTime.now() : m.getLastSuccessfulTest());
            if (success && responseTimeMs != null) {
                Integer current = m.getAverageResponseTimeMs();
                m.setAverageResponseTimeMs(current != null ? (current + responseTimeMs.intValue()) / 2 : responseTimeMs.intValue());
            }
            m.setIsAvailable(success || m.getIsAvailable());
            modelRepository.save(m);
        });
    }
}
