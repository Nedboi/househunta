package com.househunt.controller.ai;

import com.househunt.dto.ai.ProviderType;
import com.househunt.model.entity.hh.AiProvider;
import com.househunt.repository.hh.AiProviderRepository;
import com.househunt.service.ai.gateway.AiGatewayException;
import com.househunt.service.ai.gateway.ProviderRegistry;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/ai/providers")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AiProviderController {

    private final AiProviderRepository providerRepository;
    private final ProviderRegistry providerRegistry;
    private final AesEncryptionService encryptionService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listProviders() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (AiProvider p : providerRepository.findAll()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
            item.put("name", p.getName());
            item.put("providerType", p.getProviderType());
            item.put("apiEndpoint", p.getApiEndpoint());
            item.put("modelName", p.getModelName());
            item.put("isActive", p.getIsActive());
            item.put("priority", p.getPriority());
            item.put("configJson", p.getConfigJson());
            item.put("registered", providerRegistry.isRegistered(p.getName()));
            item.put("hasApiKey", p.getApiKeyEncrypted() != null && !p.getApiKeyEncrypted().isBlank());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<?> addProvider(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        String providerType = (String) body.get("providerType");
        String apiEndpoint = (String) body.get("apiEndpoint");
        String apiKey = (String) body.get("apiKey");
        String modelName = (String) body.get("modelName");
        Boolean isActive = body.containsKey("isActive") ? (Boolean) body.get("isActive") : true;
        Integer priority = body.containsKey("priority") ? ((Number) body.get("priority")).intValue() : 0;

        AiProvider provider = AiProvider.builder()
                .name(name).providerType(providerType).apiEndpoint(apiEndpoint)
                .apiKeyEncrypted(apiKey != null ? encryptionService.encrypt(apiKey) : null)
                .modelName(modelName).isActive(isActive).priority(priority)
                .configJson(body.containsKey("configJson") ? (String) body.get("configJson") : "{}")
                .build();
        providerRepository.save(provider);
        log.info("Provider added: {} ({})", name, providerType);
        return ResponseEntity.ok(Map.of("status", "created", "id", provider.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProvider(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        AiProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Provider not found: " + id, null, null, false, null));
        if (body.containsKey("name")) provider.setName((String) body.get("name"));
        if (body.containsKey("providerType")) provider.setProviderType((String) body.get("providerType"));
        if (body.containsKey("apiEndpoint")) provider.setApiEndpoint((String) body.get("apiEndpoint"));
        if (body.containsKey("apiKey") && body.get("apiKey") != null && !((String) body.get("apiKey")).isBlank()) {
            String key = (String) body.get("apiKey");
            if (!key.startsWith("****")) provider.setApiKeyEncrypted(encryptionService.encrypt(key));
        }
        if (body.containsKey("modelName")) provider.setModelName((String) body.get("modelName"));
        if (body.containsKey("isActive")) provider.setIsActive((Boolean) body.get("isActive"));
        if (body.containsKey("priority")) provider.setPriority(((Number) body.get("priority")).intValue());
        providerRepository.save(provider);
        return ResponseEntity.ok(Map.of("status", "updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProvider(@PathVariable Long id) {
        providerRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("status", "deleted"));
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<?> toggleProvider(@PathVariable Long id) {
        AiProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Provider not found: " + id, null, null, false, null));
        provider.setIsActive(!provider.getIsActive());
        providerRepository.save(provider);
        return ResponseEntity.ok(Map.of("status", "toggled", "isActive", provider.getIsActive()));
    }

    @PostMapping("/{id}/test")
    public ResponseEntity<?> testProvider(@PathVariable Long id) {
        AiProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new AiGatewayException("Provider not found: " + id, null, null, false, null));
        String decryptedKey;
        try {
            decryptedKey = provider.getApiKeyEncrypted() != null ? encryptionService.decrypt(provider.getApiKeyEncrypted()) : null;
        } catch (Exception e) {
            decryptedKey = provider.getApiKeyEncrypted();
        }
        boolean reachable = decryptedKey != null && !decryptedKey.isBlank()
                && provider.getApiEndpoint() != null && !provider.getApiEndpoint().isBlank();
        providerRepository.save(provider);
        return ResponseEntity.ok(Map.of(
                "status", reachable ? "reachable" : "misconfigured",
                "provider", provider.getName(),
                "endpoint", provider.getApiEndpoint(),
                "message", reachable ? "Endpoint configured" : "Missing API key or endpoint"
        ));
    }

    @GetMapping("/types")
    public ResponseEntity<List<String>> providerTypes() {
        List<String> types = Arrays.stream(ProviderType.values()).map(Enum::name).collect(Collectors.toList());
        return ResponseEntity.ok(types);
    }
}
