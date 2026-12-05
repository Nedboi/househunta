package com.househunt.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.PaymentGatewayConfig;
import com.househunt.model.entity.PaymentTransaction;
import com.househunt.model.entity.SubscriptionPackage;
import com.househunt.model.entity.User;
import com.househunt.model.enums.PlanType;
import com.househunt.repository.PaymentGatewayConfigRepository;
import com.househunt.repository.PaymentTransactionRepository;
import com.househunt.repository.SubscriptionPackageRepository;
import com.househunt.repository.UserRepository;
import com.househunt.service.ai.security.AesEncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class FlutterwavePaymentService {

    private final PaymentGatewayConfigRepository gatewayConfigRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final SubscriptionPackageRepository packageRepository;
    private final UserRepository userRepository;
    private final SubscriptionService subscriptionService;
    private final AesEncryptionService encryptionService;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Autowired
    public FlutterwavePaymentService(PaymentGatewayConfigRepository gatewayConfigRepository,
                                     PaymentTransactionRepository transactionRepository,
                                     SubscriptionPackageRepository packageRepository,
                                     UserRepository userRepository,
                                     SubscriptionService subscriptionService,
                                     AesEncryptionService encryptionService,
                                     ObjectMapper objectMapper,
                                     RestTemplateBuilder restTemplateBuilder) {
        this.gatewayConfigRepository = gatewayConfigRepository;
        this.transactionRepository = transactionRepository;
        this.packageRepository = packageRepository;
        this.userRepository = userRepository;
        this.subscriptionService = subscriptionService;
        this.encryptionService = encryptionService;
        this.objectMapper = objectMapper;
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(java.time.Duration.ofSeconds(10))
                .setReadTimeout(java.time.Duration.ofSeconds(30))
                .build();
    }

    private static final String BASE_URL = "https://api.flutterwave.com/v3";

    /**
     * Get the active Flutterwave gateway config and decrypt the secret key
     */
    private String getDecryptedSecretKey() {
        PaymentGatewayConfig config = gatewayConfigRepository.findByProviderAndIsActiveTrue("flutterwave");
        if (config == null || !config.isUsable()) {
            throw new IllegalStateException("Flutterwave gateway is not configured or not active");
        }
        try {
            return encryptionService.decrypt(config.getSecretKeyEncrypted());
        } catch (Exception e) {
            log.error("Failed to decrypt Flutterwave secret key", e);
            throw new IllegalStateException("Failed to decrypt Flutterwave secret key");
        }
    }

    /**
     * Initialize a payment with Flutterwave
     */
    @Transactional
    public Map<String, Object> initializePayment(Long userId, Long packageId, String customerEmail,
                                                 String customerName, String phoneNumber) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        // Validate package
        SubscriptionPackage pkg = packageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription package not found: " + packageId));

        if (!pkg.getIsActive()) {
            throw new IllegalArgumentException("Subscription package is not active");
        }

        // Generate unique transaction reference
        String txRef = "HH_" + userId + "_" + System.currentTimeMillis();

        // Create pending transaction record
        PaymentTransaction transaction = PaymentTransaction.builder()
                .userId(userId)
                .packageId(packageId)
                .txRef(txRef)
                .amount(pkg.getPrice())
                .currency(pkg.getCurrency() != null ? pkg.getCurrency() : "USD")
                .status(PaymentTransaction.PaymentStatus.PENDING)
                .build();
        transaction = transactionRepository.save(transaction);

        // Build Flutterwave payment request
        String secretKey = getDecryptedSecretKey();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("tx_ref", txRef);
        payload.put("amount", pkg.getPrice().doubleValue());
        payload.put("currency", pkg.getCurrency() != null ? pkg.getCurrency() : "USD");
        payload.put("payment_options", "card,mobilemoney,ussd,banktransfer");
        payload.put("customer", Map.of(
                "email", customerEmail != null ? customerEmail : user.getEmail(),
                "name", customerName != null ? customerName : user.getEmail(),
                "phone_number", phoneNumber
        ));
        payload.put("customizations", Map.of(
                "title", "HouseHunta Subscription",
                "description", "Subscribe to " + pkg.getName() + " plan",
                "logo", "https://househunta.com/logo.png"
        ));
        payload.put("meta", Map.of(
                "user_id", userId,
                "package_id", packageId,
                "tx_ref", txRef
        ));
        payload.put("redirect_url", "https://househunta.com/payment/success");
        payload.put("callback_url", "https://api.househunta.com/api/v1/payment/flutterwave/webhook");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(secretKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    BASE_URL + "/payments",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            JsonNode responseBody = objectMapper.readTree(response.getBody());
            boolean success = responseBody.has("status") && "success".equals(responseBody.get("status").asText());

            if (success) {
                JsonNode data = responseBody.get("data");
                String flutterwaveRef = data.has("flw_ref") ? data.get("flw_ref").asText() : null;
                String paymentLink = data.has("link") ? data.get("link").asText() : null;

                // Update transaction with Flutterwave ref
                transaction.setFlutterwaveRef(flutterwaveRef);
                transactionRepository.save(transaction);

                return Map.of(
                        "success", true,
                        "transactionId", transaction.getId(),
                        "txRef", txRef,
                        "flutterwaveRef", flutterwaveRef,
                        "paymentLink", paymentLink,
                        "amount", pkg.getPrice(),
                        "currency", pkg.getCurrency() != null ? pkg.getCurrency() : "USD",
                        "message", "Payment initialized successfully"
                );
            } else {
                String errorMessage = responseBody.has("message") ? responseBody.get("message").asText() : "Payment initialization failed";
                transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
                transactionRepository.save(transaction);

                return Map.of(
                        "success", false,
                        "transactionId", transaction.getId(),
                        "txRef", txRef,
                        "message", errorMessage
                );
            }
        } catch (HttpClientErrorException e) {
            log.error("Flutterwave API error: {}", e.getResponseBodyAsString());
            transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
            transactionRepository.save(transaction);

            return Map.of(
                    "success", false,
                    "transactionId", transaction.getId(),
                    "txRef", txRef,
                    "message", "Flutterwave API error: " + e.getStatusCode()
            );
        } catch (ResourceAccessException e) {
            log.error("Flutterwave connection error: {}", e.getMessage());
            transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
            transactionRepository.save(transaction);

            return Map.of(
                    "success", false,
                    "transactionId", transaction.getId(),
                    "txRef", txRef,
                    "message", "Payment service unavailable"
            );
        } catch (Exception e) {
            log.error("Payment initialization error: {}", e.getMessage(), e);
            transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
            transactionRepository.save(transaction);

            return Map.of(
                    "success", false,
                    "transactionId", transaction.getId(),
                    "txRef", txRef,
                    "message", "Payment initialization failed: " + e.getMessage()
            );
        }
    }

    /**
     * Verify a payment with Flutterwave
     */
    @Transactional
    public Map<String, Object> verifyPayment(String txRef) {
        PaymentTransaction transaction = transactionRepository.findByTxRef(txRef)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + txRef));

        if (transaction.getStatus() == PaymentTransaction.PaymentStatus.SUCCESSFUL) {
            return Map.of(
                    "success", true,
                    "status", "already_verified",
                    "message", "Payment already verified",
                    "transactionId", transaction.getId()
            );
        }

        String secretKey = getDecryptedSecretKey();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(secretKey);

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    BASE_URL + "/transactions/" + txRef + "/verify",
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            JsonNode responseBody = objectMapper.readTree(response.getBody());
            boolean success = responseBody.has("status") && "success".equals(responseBody.get("status").asText());

            if (success) {
                JsonNode data = responseBody.get("data");
                String status = data.has("status") ? data.get("status").asText() : null;
                String amount = data.has("amount") ? data.get("amount").asText() : null;
                String currency = data.has("currency") ? data.get("currency").asText() : null;
                String flwRef = data.has("flw_ref") ? data.get("flw_ref").asText() : null;

                transaction.setFlutterwaveRef(flwRef);
                transaction.setPaymentDate(LocalDateTime.now());

                if ("successful".equalsIgnoreCase(status)) {
                    transaction.setStatus(PaymentTransaction.PaymentStatus.SUCCESSFUL);
                    transactionRepository.save(transaction);

                    // Activate subscription for the user
                    Long userId = transaction.getUserId();
                    Long packageId = transaction.getPackageId();

                    if (packageId != null) {
                        SubscriptionPackage pkg = packageRepository.findById(packageId).orElse(null);
                        if (pkg != null) {
                            // Cancel existing subscriptions and create new one
                            com.househunt.model.entity.Subscription subscription =
                                    subscriptionService.subscribe(
                                            userId,
                                            pkg.getPlanType(),
                                            txRef,
                                            new BigDecimal(amount != null ? amount : "0")
                                    );
                            log.info("Subscription activated for user {} on package {}", userId, pkg.getName());
                        }
                    }

                    return Map.of(
                            "success", true,
                            "status", "successful",
                            "message", "Payment verified and subscription activated",
                            "transactionId", transaction.getId(),
                            "amount", transaction.getAmount(),
                            "currency", transaction.getCurrency()
                    );
                } else {
                    transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
                    transactionRepository.save(transaction);

                    return Map.of(
                            "success", false,
                            "status", status,
                            "message", "Payment was not successful",
                            "transactionId", transaction.getId()
                    );
                }
            } else {
                String errorMessage = responseBody.has("message") ? responseBody.get("message").asText() : "Verification failed";
                transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
                transactionRepository.save(transaction);

                return Map.of(
                        "success", false,
                        "status", "failed",
                        "message", errorMessage,
                        "transactionId", transaction.getId()
                );
            }
        } catch (HttpClientErrorException e) {
            log.error("Flutterwave verification error: {}", e.getResponseBodyAsString());
            transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
            transactionRepository.save(transaction);

            return Map.of(
                    "success", false,
                    "status", "error",
                    "message", "Flutterwave API error: " + e.getStatusCode(),
                    "transactionId", transaction.getId()
            );
        } catch (Exception e) {
            log.error("Payment verification error: {}", e.getMessage(), e);
            return Map.of(
                    "success", false,
                    "status", "error",
                    "message", "Verification failed: " + e.getMessage(),
                    "transactionId", transaction.getId()
            );
        }
    }

    /**
     * Handle Flutterwave webhook callback
     */
    @Transactional
    public Map<String, Object> handleWebhook(JsonNode webhookData) {
        try {
            String eventType = webhookData.has("event") ? webhookData.get("event").asText() : null;
            JsonNode data = webhookData.get("data");

            if (data == null) {
                return Map.of("success", false, "message", "No data in webhook");
            }

            String txRef = data.has("tx_ref") ? data.get("tx_ref").asText() : null;
            String status = data.has("status") ? data.get("status").asText() : null;
            String flwRef = data.has("flw_ref") ? data.get("flw_ref").asText() : null;

            if (txRef == null) {
                return Map.of("success", false, "message", "No tx_ref in webhook");
            }

            PaymentTransaction transaction = transactionRepository.findByTxRef(txRef)
                    .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + txRef));

            transaction.setFlutterwaveRef(flwRef);
            transaction.setPaymentDate(LocalDateTime.now());

            if ("charge.completed".equals(eventType) && "successful".equalsIgnoreCase(status)) {
                transaction.setStatus(PaymentTransaction.PaymentStatus.SUCCESSFUL);
                transactionRepository.save(transaction);

                // Activate subscription
                Long userId = transaction.getUserId();
                Long packageId = transaction.getPackageId();

                if (packageId != null) {
                    SubscriptionPackage pkg = packageRepository.findById(packageId).orElse(null);
                    if (pkg != null) {
                        String amountStr = data.has("amount") ? data.get("amount").asText() : "0";
                        subscriptionService.subscribe(
                                userId,
                                pkg.getPlanType(),
                                txRef,
                                new BigDecimal(amountStr)
                        );
                        log.info("Webhook: Subscription activated for user {} on package {}", userId, pkg.getName());
                    }
                }

                return Map.of("success", true, "message", "Webhook processed successfully");
            } else {
                transaction.setStatus(PaymentTransaction.PaymentStatus.FAILED);
                transactionRepository.save(transaction);
                return Map.of("success", true, "message", "Payment failed webhook recorded");
            }
        } catch (Exception e) {
            log.error("Webhook processing error: {}", e.getMessage(), e);
            return Map.of("success", false, "message", "Webhook processing failed: " + e.getMessage());
        }
    }

    /**
     * Get payment transactions for a user
     */
    public List<PaymentTransaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserIdAndStatus(userId, PaymentTransaction.PaymentStatus.SUCCESSFUL).stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .toList();
    }

    /**
     * Get all payment transactions (admin)
     */
    public List<PaymentTransaction> getAllTransactions() {
        return transactionRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
    }
}
