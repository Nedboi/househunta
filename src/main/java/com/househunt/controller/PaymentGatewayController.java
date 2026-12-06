package com.househunt.controller;

import com.househunt.model.entity.PaymentGatewayConfig;
import com.househunt.model.entity.PaymentTransaction;
import com.househunt.model.entity.SubscriptionPackage;
import com.househunt.model.entity.SwipeLimitConfig;
import com.househunt.model.enums.PlanType;
import com.househunt.repository.PaymentGatewayConfigRepository;
import com.househunt.repository.PaymentTransactionRepository;
import com.househunt.repository.SubscriptionPackageRepository;
import com.househunt.repository.SwipeLimitConfigRepository;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.Sort;

@RestController
@RequestMapping("/api/v1/admin/payment-gateway")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class PaymentGatewayController {

    private final PaymentGatewayConfigRepository gatewayConfigRepository;
    private final SubscriptionPackageRepository packageRepository;
    private final SwipeLimitConfigRepository swipeLimitConfigRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final AesEncryptionService encryptionService;

    // ==================== FLUTTERWAVE CONFIG ====================

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getFlutterwaveConfig() {
        PaymentGatewayConfig config = gatewayConfigRepository.findByProviderAndIsActiveTrue("flutterwave");
        Map<String, Object> response = new HashMap<>();
        if (config != null) {
            response.put("id", config.getId());
            response.put("provider", config.getProvider());
            response.put("isActive", config.getIsActive());
            response.put("isTestMode", config.getIsTestMode());
            response.put("webhookUrl", config.getWebhookUrl());
            response.put("hasSecretKey", config.getSecretKeyEncrypted() != null && !config.getSecretKeyEncrypted().isBlank());
            response.put("hasPublicKey", config.getPublicKeyEncrypted() != null && !config.getPublicKeyEncrypted().isBlank());
            response.put("createdAt", config.getCreatedAt());
            response.put("updatedAt", config.getUpdatedAt());
        } else {
            response.put("isActive", false);
            response.put("hasSecretKey", false);
            response.put("hasPublicKey", false);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/config")
    @Transactional
    public ResponseEntity<Map<String, Object>> saveFlutterwaveConfig(@RequestBody Map<String, Object> body) {
        String secretKey = (String) body.get("secretKey");
        String publicKey = (String) body.get("publicKey");
        String encryptionKey = (String) body.get("encryptionKey");
        Boolean isActive = body.containsKey("isActive") ? (Boolean) body.get("isActive") : true;
        Boolean isTestMode = body.containsKey("isTestMode") ? (Boolean) body.get("isTestMode") : true;
        String webhookUrl = (String) body.get("webhookUrl");

        if (secretKey == null || secretKey.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Secret key is required"));
        }

        PaymentGatewayConfig config = gatewayConfigRepository.findByProviderAndIsActiveTrue("flutterwave");
        if (config == null) {
            config = gatewayConfigRepository.findByProviderAndIsActiveTrue("flutterwave");
            if (config == null) {
                config = new PaymentGatewayConfig();
                config.setProvider("flutterwave");
            }
        }

        config.setSecretKeyEncrypted(encryptionService.encrypt(secretKey));
        if (publicKey != null && !publicKey.isBlank()) {
            config.setPublicKeyEncrypted(encryptionService.encrypt(publicKey));
        }
        if (encryptionKey != null && !encryptionKey.isBlank()) {
            config.setEncryptionKeyEncrypted(encryptionService.encrypt(encryptionKey));
        }
        config.setIsActive(isActive);
        config.setIsTestMode(isTestMode);
        config.setWebhookUrl(webhookUrl);

        gatewayConfigRepository.save(config);

        log.info("Flutterwave gateway config saved: active={}, testMode={}", isActive, isTestMode);

        return ResponseEntity.ok(Map.of(
                "message", "Flutterwave configuration saved successfully",
                "isActive", config.getIsActive(),
                "isTestMode", config.getIsTestMode(),
                "hasSecretKey", true
        ));
    }

    @DeleteMapping("/config")
    @Transactional
    public ResponseEntity<Map<String, Object>> deleteFlutterwaveConfig() {
        PaymentGatewayConfig config = gatewayConfigRepository.findByProviderAndIsActiveTrue("flutterwave");
        if (config != null) {
            gatewayConfigRepository.delete(config);
            return ResponseEntity.ok(Map.of("message", "Flutterwave configuration deleted"));
        }
        return ResponseEntity.notFound().build();
    }

    // ==================== GENERIC PROVIDER CONFIG (flutterwave, paystack) ====================

    @GetMapping("/config/{provider}")
    public ResponseEntity<Map<String, Object>> getProviderConfig(@PathVariable String provider) {
        PaymentGatewayConfig config = gatewayConfigRepository.findFirstByProviderOrderByIdDesc(provider.toLowerCase());
        Map<String, Object> r = new HashMap<>();
        if (config != null) {
            r.put("id", config.getId());
            r.put("provider", config.getProvider());
            r.put("isActive", config.getIsActive());
            r.put("isTestMode", config.getIsTestMode());
            r.put("webhookUrl", config.getWebhookUrl());
            r.put("hasSecretKey", has(config.getSecretKeyEncrypted()));
            r.put("hasPublicKey", has(config.getPublicKeyEncrypted()));
            r.put("updatedAt", config.getUpdatedAt());
        } else {
            r.put("isActive", false);
            r.put("hasSecretKey", false);
            r.put("hasPublicKey", false);
        }
        return ResponseEntity.ok(r);
    }

    @PostMapping("/config/{provider}")
    @Transactional
    public ResponseEntity<Map<String, Object>> saveProviderConfig(
            @PathVariable String provider, @RequestBody Map<String, Object> body) {
        String secret = str(body.get("secretKey"));
        if (!has(secret))
            return ResponseEntity.badRequest().body(Map.of("error", "Secret key is required"));

        PaymentGatewayConfig config = gatewayConfigRepository.findFirstByProviderOrderByIdDesc(provider.toLowerCase());
        if (config == null) {
            config = new PaymentGatewayConfig();
            config.setProvider(provider.toLowerCase());
        }
        config.setSecretKeyEncrypted(encryptionService.encrypt(secret));
        if (has(str(body.get("publicKey"))))
            config.setPublicKeyEncrypted(encryptionService.encrypt(str(body.get("publicKey"))));
        if (has(str(body.get("encryptionKey"))))
            config.setEncryptionKeyEncrypted(encryptionService.encrypt(str(body.get("encryptionKey"))));
        config.setIsActive(body.containsKey("isActive") ? (Boolean) body.get("isActive") : true);
        config.setIsTestMode(body.containsKey("isTestMode") ? (Boolean) body.get("isTestMode") : true);
        config.setWebhookUrl(str(body.get("webhookUrl")));
        gatewayConfigRepository.save(config);

        log.info("{} gateway config saved: active={}, testMode={}", provider, config.getIsActive(), config.getIsTestMode());
        return ResponseEntity.ok(Map.of(
                "message", provider + " configuration saved successfully",
                "isActive", config.getIsActive(),
                "isTestMode", config.getIsTestMode(),
                "hasSecretKey", true));
    }

    @DeleteMapping("/config/{provider}")
    @Transactional
    public ResponseEntity<Map<String, Object>> deleteProviderConfig(@PathVariable String provider) {
        PaymentGatewayConfig config = gatewayConfigRepository.findFirstByProviderOrderByIdDesc(provider.toLowerCase());
        if (config != null) {
            gatewayConfigRepository.delete(config);
            return ResponseEntity.ok(Map.of("message", provider + " configuration deleted"));
        }
        return ResponseEntity.notFound().build();
    }

    private boolean has(String s) { return s != null && !s.isBlank(); }
    private String str(Object o) { return o == null ? null : String.valueOf(o); }

    // ==================== SUBSCRIPTION PACKAGES ====================

    @GetMapping("/packages")
    public ResponseEntity<List<Map<String, Object>>> getSubscriptionPackages() {
        List<SubscriptionPackage> packages = packageRepository.findByIsActiveTrueOrderBySortOrderAsc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (SubscriptionPackage pkg : packages) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", pkg.getId());
            item.put("name", pkg.getName());
            item.put("planType", pkg.getPlanType());
            item.put("description", pkg.getDescription());
            item.put("price", pkg.getPrice());
            item.put("currency", pkg.getCurrency());
            item.put("durationDays", pkg.getDurationDays());
            item.put("swipeLimit", pkg.getSwipeLimit());
            item.put("isUnlimitedSwipes", pkg.isUnlimitedSwipes());
            item.put("featuresJson", pkg.getFeaturesJson());
            item.put("isActive", pkg.getIsActive());
            item.put("isDefault", pkg.getIsDefault());
            item.put("sortOrder", pkg.getSortOrder());
            item.put("createdAt", pkg.getCreatedAt());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/packages")
    @Transactional
    public ResponseEntity<Map<String, Object>> createSubscriptionPackage(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        String planTypeStr = (String) body.get("planType");
        String description = (String) body.get("description");
        BigDecimal price = new BigDecimal(body.get("price").toString());
        String currency = (String) body.getOrDefault("currency", "USD");
        Integer durationDays = ((Number) body.get("durationDays")).intValue();
        Integer swipeLimit = body.containsKey("swipeLimit") && body.get("swipeLimit") != null
                ? ((Number) body.get("swipeLimit")).intValue() : null;
        String featuresJson = (String) body.get("featuresJson");
        Boolean isActive = body.containsKey("isActive") ? (Boolean) body.get("isActive") : true;
        Boolean isDefault = body.containsKey("isDefault") ? (Boolean) body.get("isDefault") : false;
        Integer sortOrder = body.containsKey("sortOrder") ? ((Number) body.get("sortOrder")).intValue() : 0;

        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Package name is required"));
        }

        PlanType planType = PlanType.valueOf(planTypeStr);

        // If setting as default, unset other defaults
        if (isDefault != null && isDefault) {
            packageRepository.findByIsDefaultTrue().ifPresent(existing -> {
                existing.setIsDefault(false);
                packageRepository.save(existing);
            });
        }

        SubscriptionPackage pkg = SubscriptionPackage.builder()
                .name(name)
                .planType(planType)
                .description(description)
                .price(price)
                .currency(currency)
                .durationDays(durationDays)
                .swipeLimit(swipeLimit)
                .featuresJson(featuresJson)
                .isActive(isActive)
                .isDefault(isDefault)
                .sortOrder(sortOrder)
                .build();

        packageRepository.save(pkg);

        log.info("Subscription package created: {} ({})", name, planType);

        return ResponseEntity.ok(Map.of(
                "message", "Subscription package created successfully",
                "id", pkg.getId(),
                "name", pkg.getName(),
                "planType", pkg.getPlanType()
        ));
    }

    @PutMapping("/packages/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> updateSubscriptionPackage(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        SubscriptionPackage pkg = packageRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription package not found: " + id));

        if (body.containsKey("name")) pkg.setName((String) body.get("name"));
        if (body.containsKey("planType")) pkg.setPlanType(PlanType.valueOf((String) body.get("planType")));
        if (body.containsKey("description")) pkg.setDescription((String) body.get("description"));
        if (body.containsKey("price")) pkg.setPrice(new BigDecimal(body.get("price").toString()));
        if (body.containsKey("currency")) pkg.setCurrency((String) body.get("currency"));
        if (body.containsKey("durationDays")) pkg.setDurationDays(((Number) body.get("durationDays")).intValue());
        if (body.containsKey("swipeLimit")) {
            pkg.setSwipeLimit(body.get("swipeLimit") != null ? ((Number) body.get("swipeLimit")).intValue() : null);
        }
        if (body.containsKey("featuresJson")) pkg.setFeaturesJson((String) body.get("featuresJson"));
        if (body.containsKey("isActive")) pkg.setIsActive((Boolean) body.get("isActive"));
        if (body.containsKey("isDefault")) {
            Boolean newDefault = (Boolean) body.get("isDefault");
            if (newDefault != null && newDefault) {
                packageRepository.findByIsDefaultTrue().ifPresent(existing -> {
                    existing.setIsDefault(false);
                    packageRepository.save(existing);
                });
            }
            pkg.setIsDefault(newDefault);
        }
        if (body.containsKey("sortOrder")) pkg.setSortOrder(((Number) body.get("sortOrder")).intValue());

        packageRepository.save(pkg);

        return ResponseEntity.ok(Map.of("message", "Subscription package updated successfully"));
    }

    @DeleteMapping("/packages/{id}")
    @Transactional
    public ResponseEntity<Map<String, Object>> deleteSubscriptionPackage(@PathVariable Long id) {
        if (!packageRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        packageRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Subscription package deleted successfully"));
    }

    // ==================== SWIPE LIMIT CONFIG ====================

    @GetMapping("/swipe-limit")
    public ResponseEntity<Map<String, Object>> getSwipeLimitConfig() {
        SwipeLimitConfig config = swipeLimitConfigRepository.findByConfigKeyAndIsActiveTrue("free_swipe_limit")
                .orElse(SwipeLimitConfig.builder()
                        .configKey("free_swipe_limit")
                        .configValue(7)
                        .description("Number of free swipes before subscription page pops up")
                        .isActive(true)
                        .build());

        Map<String, Object> response = new HashMap<>();
        response.put("configKey", config.getConfigKey());
        response.put("configValue", config.getConfigValue());
        response.put("description", config.getDescription());
        response.put("isActive", config.getIsActive());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/swipe-limit")
    @Transactional
    public ResponseEntity<Map<String, Object>> updateSwipeLimitConfig(@RequestBody Map<String, Object> body) {
        Integer newLimit = ((Number) body.get("configValue")).intValue();
        String description = (String) body.get("description");

        if (newLimit < 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Swipe limit must be non-negative"));
        }

        SwipeLimitConfig config = swipeLimitConfigRepository.findByConfigKeyAndIsActiveTrue("free_swipe_limit")
                .orElseGet(() -> SwipeLimitConfig.builder()
                        .configKey("free_swipe_limit")
                        .configValue(7)
                        .isActive(true)
                        .build());

        config.setConfigValue(newLimit);
        if (description != null) config.setDescription(description);
        config.setIsActive(true);

        swipeLimitConfigRepository.save(config);

        log.info("Swipe limit config updated: {} swipes", newLimit);

        return ResponseEntity.ok(Map.of(
                "message", "Swipe limit configuration updated",
                "configValue", config.getConfigValue()
        ));
    }

    // ==================== PAYMENT TRANSACTIONS (ADMIN VIEW) ====================

    @GetMapping("/transactions")
    public ResponseEntity<List<Map<String, Object>>> getAllTransactions() {
        List<PaymentTransaction> transactions = transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Map<String, Object>> result = new ArrayList<>();
        for (PaymentTransaction tx : transactions) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", tx.getId());
            item.put("userId", tx.getUserId());
            item.put("packageId", tx.getPackageId());
            item.put("txRef", tx.getTxRef());
            item.put("flutterwaveRef", tx.getFlutterwaveRef());
            item.put("amount", tx.getAmount());
            item.put("currency", tx.getCurrency());
            item.put("status", tx.getStatus());
            item.put("paymentDate", tx.getPaymentDate());
            item.put("createdAt", tx.getCreatedAt());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }
}
