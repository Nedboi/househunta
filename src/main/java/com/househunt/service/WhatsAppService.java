package com.househunt.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.config.WhatsAppConfig;
import com.househunt.model.entity.NotificationLog;
import com.househunt.model.entity.User;
import com.househunt.model.enums.NotificationStatus;
import com.househunt.model.enums.NotificationType;
import com.househunt.repository.NotificationLogRepository;
import com.househunt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Service for sending WhatsApp notifications via Cloud API
 * Implements message queue for async processing with retry mechanism
 * Supports template messages, media messages, and interactive messages
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppService {

    private final WhatsAppConfig whatsAppConfig;
    private final WhatsAppCredentialService credentialService;
    private final UserRepository userRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;

    private static final String WHATSAPP_API_URL = "https://graph.facebook.com";
    private static final String RATE_LIMIT_DAILY_PREFIX = "whatsapp:daily:";
    private static final String RATE_LIMIT_HOURLY_PREFIX = "whatsapp:hourly:";
    private static final String MESSAGE_QUEUE_KEY = "whatsapp:message:queue";
    private static final String RETRY_QUEUE_KEY = "whatsapp:retry:queue";
    private static final String STOP_KEYWORDS = "STOP,UNSUBSCRIBE,QUIT,CANCEL,END,OPTOUT";

    @Value("${rate-limit.whatsapp.messages-per-day:500}")
    private int maxMessagesPerDay;

    @Value("${rate-limit.whatsapp.messages-per-hour:50}")
    private int maxMessagesPerHour;

    @Value("${whatsapp.default-country-code:234}")
    private String defaultCountryCode;

    @Value("${whatsapp.max-retry-attempts:3}")
    private int maxRetryAttempts;

    @Value("${whatsapp.retry-delay-ms:1000}")
    private long retryDelayMs;

    /**
     * Send a WhatsApp message to a user by their ID (ASYNC with queue)
     */
    @Async("taskExecutor")
    public void sendMessageAsync(Long userId, String message, NotificationType notificationType) {
        queueMessage(userId, message, notificationType);
    }

    /**
     * Queue a message for async processing
     * Uses Redis list as message queue for reliability
     */
    public void queueMessage(Long userId, String message, NotificationType notificationType) {
        try {
            MessageJob job = MessageJob.builder()
                    .userId(userId)
                    .message(message)
                    .type(notificationType)
                    .retryCount(0)
                    .createdAt(LocalDateTime.now())
                    .build();

            String jobJson = objectMapper.writeValueAsString(job);
            redisTemplate.opsForList().leftPush(MESSAGE_QUEUE_KEY, jobJson);

            log.info("Message queued for user {}: type={}", userId, notificationType);
        } catch (Exception e) {
            log.error("Failed to queue message for user {}: {}", userId, e.getMessage());
            // Fallback to direct send if queue fails
            sendMessage(userId, message, notificationType);
        }
    }

    /**
     * Process messages from queue (called by scheduled task)
     */
    public void processMessageQueue() {
        try {
            String jobJson = redisTemplate.opsForList().rightPop(MESSAGE_QUEUE_KEY);
            if (jobJson != null) {
                MessageJob job = objectMapper.readValue(jobJson, MessageJob.class);
                boolean success = sendMessage(job.getUserId(), job.getMessage(), job.getType());

                if (!success && job.getRetryCount() < maxRetryAttempts) {
                    // Re-queue with exponential backoff
                    job.setRetryCount(job.getRetryCount() + 1);
                    long delay = retryDelayMs * (long) Math.pow(2, job.getRetryCount());
                    String retryJobJson = objectMapper.writeValueAsString(job);
                    redisTemplate.opsForList().leftPush(RETRY_QUEUE_KEY, retryJobJson);
                    redisTemplate.expire(RETRY_QUEUE_KEY, delay, TimeUnit.MILLISECONDS);

                    log.warn("Message send failed for user {}, re-queueing with delay {}ms",
                            job.getUserId(), delay);
                }
            }
        } catch (Exception e) {
            log.error("Error processing message queue: {}", e.getMessage());
        }
    }

    /**
     * Process retry queue with exponential backoff
     */
    public void processRetryQueue() {
        try {
            String jobJson = redisTemplate.opsForList().rightPop(RETRY_QUEUE_KEY);
            if (jobJson != null) {
                MessageJob job = objectMapper.readValue(jobJson, MessageJob.class);
                boolean success = sendMessage(job.getUserId(), job.getMessage(), job.getType());

                if (!success && job.getRetryCount() < maxRetryAttempts) {
                    job.setRetryCount(job.getRetryCount() + 1);
                    long delay = retryDelayMs * (long) Math.pow(2, job.getRetryCount());
                    String retryJobJson = objectMapper.writeValueAsString(job);
                    redisTemplate.opsForList().leftPush(RETRY_QUEUE_KEY, retryJobJson);
                    redisTemplate.expire(RETRY_QUEUE_KEY, delay, TimeUnit.MILLISECONDS);
                }
            }
        } catch (Exception e) {
            log.error("Error processing retry queue: {}", e.getMessage());
        }
    }

    /**
     * Send a WhatsApp message to a user by their ID
     * Includes rate limiting to prevent account ban
     */
    public boolean sendMessage(Long userId, String message, NotificationType notificationType) {
        if (!credentialService.enabled()) {
            log.debug("WhatsApp disabled in admin credential settings");
            return false;
        }
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty()) {
            log.warn("User not found: {}", userId);
            return false;
        }

        User user = userOpt.get();

        // Check if user has WhatsApp opt-in
        if (user.getWhatsappNumber() == null || !Boolean.TRUE.equals(user.getWhatsappOptIn())) {
            log.debug("User {} has not opted in for WhatsApp notifications", userId);
            return false;
        }

        // Check if user has opted out
        if (Boolean.TRUE.equals(user.getWhatsappOptOut())) {
            log.debug("User {} has opted out of WhatsApp notifications", userId);
            return false;
        }

        // Check rate limits before sending
        if (!checkRateLimit(userId)) {
            log.warn("Rate limit exceeded for user {}. Message not sent.", userId);
            return false;
        }

        return sendWhatsAppMessage(user.getWhatsappNumber(), message, userId, notificationType);
    }

    /**
     * Send a WhatsApp message with retry mechanism
     * Uses exponential backoff: 1s, 2s, 4s between retries
     */
    @org.springframework.retry.annotation.Retryable(retryFor = Exception.class, maxAttempts = 3, backoff = @org.springframework.retry.annotation.Backoff(delay = 1000, multiplier = 2))
    public boolean sendMessageWithRetry(Long userId, String message, NotificationType notificationType) {
        log.info("Sending WhatsApp message with retry to user: {}", userId);
        return sendMessage(userId, message, notificationType);
    }

    /**
     * Send a WhatsApp message to a specific phone number
     */
    public boolean sendMessageToPhone(String phoneNumber, String message) {
        return sendWhatsAppMessage(phoneNumber, message, null, NotificationType.MESSAGE);
    }

    /**
     * Send a template message (for initial contact per WhatsApp policy)
     */
    public boolean sendTemplateMessage(Long userId, String templateName,
            Map<String, String> parameters, NotificationType notificationType) {
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty() || userOpt.get().getWhatsappNumber() == null) {
            return false;
        }

        // Check rate limits for template messages too
        if (!checkRateLimit(userId)) {
            log.warn("Rate limit exceeded for template message to user {}", userId);
            return false;
        }

        NotificationLog notificationLog = NotificationLog.builder()
                .userId(userId)
                .type(notificationType)
                .status(NotificationStatus.PENDING)
                .payload("Template: " + templateName)
                .build();

        try {
            String formattedPhone = formatPhoneNumber(userOpt.get().getWhatsappNumber());

            String url = String.format("%s/%s/%s/messages",
                    WHATSAPP_API_URL,
                    credentialService.apiVersion(),
                    credentialService.phoneNumberId());

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("to", formattedPhone);
            body.put("type", "template");

            // Build template object with components
            Map<String, Object> template = new HashMap<>();
            template.put("name", templateName);
            template.put("language", Map.of("code", "en"));

            // Add parameters if provided
            if (parameters != null && !parameters.isEmpty()) {
                List<Map<String, Object>> components = new ArrayList<>();
                Map<String, Object> bodyComponent = new HashMap<>();
                bodyComponent.put("type", "body");

                List<Map<String, String>> params = new ArrayList<>();
                for (Map.Entry<String, String> entry : parameters.entrySet()) {
                    params.add(Map.of("type", "text", "text", entry.getValue()));
                }
                bodyComponent.put("parameters", params);
                components.add(bodyComponent);
                template.put("components", components);
            }

            body.put("template", template);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(credentialService.accessToken());

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                log.info("Template message sent successfully to {}", formattedPhone);
                notificationLog.setStatus(NotificationStatus.SENT);

                // Extract message ID
                extractMessageId(response.getBody(), notificationLog);
                notificationLogRepository.save(notificationLog);
                return true;
            }

            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage("HTTP Status: " + response.getStatusCode());
            notificationLogRepository.save(notificationLog);
            return false;

        } catch (Exception e) {
            log.error("Failed to send template message: {}", e.getMessage());
            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage(e.getMessage());
            notificationLogRepository.save(notificationLog);
            return false;
        }
    }

    /**
     * Send a media message (image, document, video)
     */
    public boolean sendMediaMessage(Long userId, String mediaUrl, String mediaType,
            String caption, NotificationType notificationType) {
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty() || userOpt.get().getWhatsappNumber() == null) {
            return false;
        }

        if (!checkRateLimit(userId)) {
            log.warn("Rate limit exceeded for media message to user {}", userId);
            return false;
        }

        NotificationLog notificationLog = NotificationLog.builder()
                .userId(userId)
                .type(notificationType)
                .status(NotificationStatus.PENDING)
                .payload("Media: " + mediaType + " - " + mediaUrl)
                .build();

        try {
            String formattedPhone = formatPhoneNumber(userOpt.get().getWhatsappNumber());

            String url = String.format("%s/%s/%s/messages",
                    WHATSAPP_API_URL,
                    credentialService.apiVersion(),
                    credentialService.phoneNumberId());

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("to", formattedPhone);
            body.put("type", mediaType);

            Map<String, Object> media = new HashMap<>();
            media.put("link", mediaUrl);
            if (caption != null && !caption.isEmpty()) {
                media.put("caption", caption);
            }
            body.put(mediaType, media);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(credentialService.accessToken());

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                log.info("Media message sent successfully to {}", formattedPhone);
                notificationLog.setStatus(NotificationStatus.SENT);
                extractMessageId(response.getBody(), notificationLog);
                notificationLogRepository.save(notificationLog);
                return true;
            }

            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage("HTTP Status: " + response.getStatusCode());
            notificationLogRepository.save(notificationLog);
            return false;

        } catch (Exception e) {
            log.error("Failed to send media message: {}", e.getMessage());
            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage(e.getMessage());
            notificationLogRepository.save(notificationLog);
            return false;
        }
    }

    /**
     * Send an interactive message with quick reply buttons
     */
    public boolean sendInteractiveMessage(Long userId, String bodyText,
            List<Map<String, String>> buttons, NotificationType notificationType) {
        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isEmpty() || userOpt.get().getWhatsappNumber() == null) {
            return false;
        }

        if (!checkRateLimit(userId)) {
            log.warn("Rate limit exceeded for interactive message to user {}", userId);
            return false;
        }

        NotificationLog notificationLog = NotificationLog.builder()
                .userId(userId)
                .type(notificationType)
                .status(NotificationStatus.PENDING)
                .payload("Interactive: " + bodyText)
                .build();

        try {
            String formattedPhone = formatPhoneNumber(userOpt.get().getWhatsappNumber());

            String url = String.format("%s/%s/%s/messages",
                    WHATSAPP_API_URL,
                    credentialService.apiVersion(),
                    credentialService.phoneNumberId());

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("to", formattedPhone);
            body.put("type", "interactive");

            Map<String, Object> interactive = new HashMap<>();
            Map<String, Object> action = new HashMap<>();
            List<Map<String, Object>> buttonList = new ArrayList<>();

            for (int i = 0; i < Math.min(buttons.size(), 3); i++) { // WhatsApp allows max 3 buttons
                Map<String, String> btn = buttons.get(i);
                Map<String, Object> button = new HashMap<>();
                button.put("type", "reply");
                button.put("reply", Map.of(
                        "id", btn.get("id"),
                        "title", btn.get("title")));
                buttonList.add(button);
            }

            action.put("buttons", buttonList);
            interactive.put("action", action);

            Map<String, Object> bodyObj = new HashMap<>();
            bodyObj.put("text", bodyText);
            interactive.put("body", bodyObj);

            body.put("interactive", interactive);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(credentialService.accessToken());

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                log.info("Interactive message sent successfully to {}", formattedPhone);
                notificationLog.setStatus(NotificationStatus.SENT);
                extractMessageId(response.getBody(), notificationLog);
                notificationLogRepository.save(notificationLog);
                return true;
            }

            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage("HTTP Status: " + response.getStatusCode());
            notificationLogRepository.save(notificationLog);
            return false;

        } catch (Exception e) {
            log.error("Failed to send interactive message: {}", e.getMessage());
            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage(e.getMessage());
            notificationLogRepository.save(notificationLog);
            return false;
        }
    }

    /**
     * Check rate limits for WhatsApp messages
     * Uses Redis to track message counts per user
     */
    private boolean checkRateLimit(Long userId) {
        try {
            String today = LocalDate.now().toString();
            String hour = LocalDate.now().toString() + ":" + java.time.LocalTime.now().getHour();

            String dailyKey = RATE_LIMIT_DAILY_PREFIX + userId + ":" + today;
            String hourlyKey = RATE_LIMIT_HOURLY_PREFIX + userId + ":" + hour;

            // Get current counts
            String dailyCountStr = redisTemplate.opsForValue().get(dailyKey);
            String hourlyCountStr = redisTemplate.opsForValue().get(hourlyKey);

            int dailyCount = dailyCountStr != null ? Integer.parseInt(dailyCountStr) : 0;
            int hourlyCount = hourlyCountStr != null ? Integer.parseInt(hourlyCountStr) : 0;

            // Check limits
            if (dailyCount >= maxMessagesPerDay) {
                log.warn("Daily rate limit exceeded for user {}: {}/{}", userId, dailyCount, maxMessagesPerDay);
                return false;
            }

            if (hourlyCount >= maxMessagesPerHour) {
                log.warn("Hourly rate limit exceeded for user {}: {}/{}", userId, hourlyCount, maxMessagesPerHour);
                return false;
            }

            // Increment counters
            redisTemplate.opsForValue().increment(dailyKey);
            redisTemplate.opsForValue().increment(hourlyKey);

            // Set expiry for keys (daily key expires in 2 days, hourly in 2 hours)
            redisTemplate.expire(dailyKey, 2, TimeUnit.DAYS);
            redisTemplate.expire(hourlyKey, 2, TimeUnit.HOURS);

            return true;
        } catch (Exception e) {
            // CRITICAL FIX: Fail-closed to prevent WhatsApp account ban
            // If Redis is unavailable, block the message to stay within rate limits
            log.error("Rate limit check failed, blocking message to prevent account ban: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get remaining message quota for a user
     */
    public Map<String, Integer> getRemainingQuota(Long userId) {
        Map<String, Integer> quota = new HashMap<>();
        try {
            String today = LocalDate.now().toString();
            String hour = LocalDate.now().toString() + ":" + java.time.LocalTime.now().getHour();

            String dailyKey = RATE_LIMIT_DAILY_PREFIX + userId + ":" + today;
            String hourlyKey = RATE_LIMIT_HOURLY_PREFIX + userId + ":" + hour;

            String dailyCountStr = redisTemplate.opsForValue().get(dailyKey);
            String hourlyCountStr = redisTemplate.opsForValue().get(hourlyKey);

            int dailyCount = dailyCountStr != null ? Integer.parseInt(dailyCountStr) : 0;
            int hourlyCount = hourlyCountStr != null ? Integer.parseInt(hourlyCountStr) : 0;

            quota.put("dailyRemaining", Math.max(0, maxMessagesPerDay - dailyCount));
            quota.put("hourlyRemaining", Math.max(0, maxMessagesPerHour - hourlyCount));
            quota.put("dailyUsed", dailyCount);
            quota.put("hourlyUsed", hourlyCount);
        } catch (Exception e) {
            quota.put("dailyRemaining", maxMessagesPerDay);
            quota.put("hourlyRemaining", maxMessagesPerHour);
            quota.put("dailyUsed", 0);
            quota.put("hourlyUsed", 0);
        }
        return quota;
    }

    /**
     * Internal method to send WhatsApp message via Cloud API
     */
    private boolean sendWhatsAppMessage(String phoneNumber, String message, Long userId,
            NotificationType notificationType) {
        NotificationLog notificationLog = NotificationLog.builder()
                .userId(userId)
                .type(notificationType)
                .status(NotificationStatus.PENDING)
                .payload(message)
                .build();

        try {
            // Format phone number (ensure it has country code)
            String formattedPhone = formatPhoneNumber(phoneNumber);

            String url = String.format("%s/%s/%s/messages",
                    WHATSAPP_API_URL,
                    credentialService.apiVersion(),
                    credentialService.phoneNumberId());

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("to", formattedPhone);
            body.put("type", "text");

            Map<String, String> textMessage = new HashMap<>();
            textMessage.put("body", message);
            body.put("text", textMessage);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(credentialService.accessToken());

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                log.info("WhatsApp message sent successfully to {}", formattedPhone);

                notificationLog.setStatus(NotificationStatus.SENT);
                extractMessageId(response.getBody(), notificationLog);
                notificationLogRepository.save(notificationLog);
                return true;
            } else {
                log.error("WhatsApp API returned status: {}", response.getStatusCode());
                notificationLog.setStatus(NotificationStatus.FAILED);
                notificationLog.setErrorMessage("HTTP Status: " + response.getStatusCode());
                notificationLogRepository.save(notificationLog);
                return false;
            }

        } catch (Exception e) {
            log.error("Failed to send WhatsApp message: {}", e.getMessage(), e);
            notificationLog.setStatus(NotificationStatus.FAILED);
            notificationLog.setErrorMessage(e.getMessage());
            notificationLogRepository.save(notificationLog);
            return false;
        }
    }

    /**
     * Extract message ID from WhatsApp API response
     */
    private void extractMessageId(String responseBody, NotificationLog notificationLog) {
        try {
            Map<String, Object> responseMap = objectMapper.readValue(responseBody,
                    new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {
                    });
            if (responseMap.containsKey("messages")) {
                java.util.List<Map<String, Object>> messages = objectMapper.convertValue(
                        responseMap.get("messages"),
                        new com.fasterxml.jackson.core.type.TypeReference<java.util.List<Map<String, Object>>>() {
                        });
                if (!messages.isEmpty() && messages.get(0).containsKey("id")) {
                    notificationLog.setWhatsappMessageId((String) messages.get(0).get("id"));
                }
            }
        } catch (Exception e) {
            log.debug("Could not parse WhatsApp response message ID");
        }
    }

    /**
     * Format phone number for international support
     * Handles various formats: 08012345678, +2348012345678, 2348012345678
     * Supports international numbers beyond Nigeria
     */
    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be empty");
        }

        // Remove any non-digit characters except +
        String cleaned = phoneNumber.replaceAll("[^\\d+]", "");

        // Remove leading + if present
        if (cleaned.startsWith("+")) {
            cleaned = cleaned.substring(1);
        }

        // If it starts with 0, replace with configured country code
        if (cleaned.startsWith("0")) {
            cleaned = defaultCountryCode + cleaned.substring(1);
        }

        // If it doesn't start with country code, add configured country code
        if (!cleaned.startsWith(defaultCountryCode)) {
            cleaned = defaultCountryCode + cleaned;
        }

        // Validate phone number length (E.164 format: max 15 digits)
        if (cleaned.length() < 10 || cleaned.length() > 15) {
            throw new IllegalArgumentException("Invalid phone number length: " + cleaned.length());
        }

        return cleaned;
    }

    /**
     * Get WhatsApp webhook verify token from config
     */
    public String getVerifyToken() {
        return credentialService.verifyToken();
    }

    /**
     * Process WhatsApp webhook payload for delivery status updates
     */
    @SuppressWarnings("unchecked")
    public void processWebhookPayload(Map<String, Object> payload) {
        try {
            log.info("Processing WhatsApp webhook payload");

            // Extract entry array
            if (payload.containsKey("entry")) {
                java.util.List<Map<String, Object>> entries = (java.util.List<Map<String, Object>>) payload
                        .get("entry");

                for (Map<String, Object> entry : entries) {
                    if (entry.containsKey("changes")) {
                        java.util.List<Map<String, Object>> changes = (java.util.List<Map<String, Object>>) entry
                                .get("changes");

                        for (Map<String, Object> change : changes) {
                            if (change.containsKey("value")) {
                                Map<String, Object> value = (Map<String, Object>) change.get("value");

                                // Process delivery status updates
                                if (value.containsKey("statuses")) {
                                    java.util.List<Map<String, Object>> statuses = (java.util.List<Map<String, Object>>) value
                                            .get("statuses");

                                    for (Map<String, Object> status : statuses) {
                                        processDeliveryStatus(status);
                                    }
                                }

                                // Process incoming messages (user replies)
                                if (value.containsKey("messages")) {
                                    java.util.List<Map<String, Object>> messages = (java.util.List<Map<String, Object>>) value
                                            .get("messages");

                                    for (Map<String, Object> message : messages) {
                                        processIncomingMessage(message, value);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Error processing WhatsApp webhook payload: {}", e.getMessage(), e);
        }
    }

    /**
     * Process individual delivery status update
     */
    private void processDeliveryStatus(Map<String, Object> status) {
        try {
            String messageId = (String) status.get("id");
            String statusValue = (String) status.get("status");

            log.info("WhatsApp delivery status update: messageId={}, status={}", messageId, statusValue);

            // Find notification log by message ID and update status
            notificationLogRepository.findByWhatsappMessageId(messageId)
                    .ifPresent(notificationLog -> {
                        switch (statusValue) {
                            case "sent":
                                notificationLog.setStatus(NotificationStatus.SENT);
                                break;
                            case "delivered":
                                notificationLog.setStatus(NotificationStatus.DELIVERED);
                                break;
                            case "read":
                                notificationLog.setStatus(NotificationStatus.READ);
                                break;
                            case "failed":
                                notificationLog.setStatus(NotificationStatus.FAILED);
                                String errors = status.containsKey("errors")
                                        ? status.get("errors").toString()
                                        : "Delivery failed";
                                notificationLog.setErrorMessage(errors);
                                break;
                        }
                        notificationLogRepository.save(notificationLog);
                        log.info("Updated notification log status to {} for message {}",
                                notificationLog.getStatus(), messageId);
                    });
        } catch (Exception e) {
            log.error("Error processing delivery status: {}", e.getMessage(), e);
        }
    }

    /**
     * Process incoming message from user
     * Handles opt-out keywords like STOP
     */
    @SuppressWarnings("unchecked")
    private void processIncomingMessage(Map<String, Object> message, Map<String, Object> value) {
        try {
            String from = (String) message.get("from");

            // Extract message text
            String messageText = "";
            if (message.containsKey("text")) {
                Map<String, Object> text = (Map<String, Object>) message.get("text");
                messageText = ((String) text.get("body")).toUpperCase().trim();
            }

            log.info("Incoming WhatsApp message from {}: {}", from, messageText);

            // Check for opt-out keywords
            if (isOptOutKeyword(messageText)) {
                handleOptOut(from);
            }

            // Check for opt-in keywords
            if (isOptInKeyword(messageText)) {
                handleOptIn(from);
            }

        } catch (Exception e) {
            log.error("Error processing incoming message: {}", e.getMessage(), e);
        }
    }

    /**
     * Check if message contains opt-out keywords
     */
    private boolean isOptOutKeyword(String message) {
        String[] keywords = STOP_KEYWORDS.split(",");
        for (String keyword : keywords) {
            if (message.contains(keyword.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if message contains opt-in keywords
     */
    private boolean isOptInKeyword(String message) {
        String[] keywords = { "START", "SUBSCRIBE", "JOIN", "YES", "OPTIN" };
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handle user opt-out from WhatsApp notifications
     */
    private void handleOptOut(String phoneNumber) {
        try {
            String formattedPhone = formatPhoneNumber(phoneNumber);
            Optional<User> userOpt = userRepository.findByWhatsappNumber(formattedPhone);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setWhatsappOptOut(true);
                userRepository.save(user);
                log.info("User {} opted out of WhatsApp notifications", user.getId());

                // Send confirmation message
                sendMessageToPhone(phoneNumber,
                        "You have been unsubscribed from WhatsApp notifications. " +
                                "Reply START to resubscribe.");
            }
        } catch (Exception e) {
            log.error("Error handling opt-out for {}: {}", phoneNumber, e.getMessage());
        }
    }

    /**
     * Handle user opt-in to WhatsApp notifications
     */
    private void handleOptIn(String phoneNumber) {
        try {
            String formattedPhone = formatPhoneNumber(phoneNumber);
            Optional<User> userOpt = userRepository.findByWhatsappNumber(formattedPhone);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setWhatsappOptOut(false);
                user.setWhatsappOptIn(true);
                userRepository.save(user);
                log.info("User {} opted in to WhatsApp notifications", user.getId());

                // Send confirmation message
                sendMessageToPhone(phoneNumber,
                        "You have been subscribed to WhatsApp notifications. " +
                                "Reply STOP to unsubscribe.");
            }
        } catch (Exception e) {
            log.error("Error handling opt-in for {}: {}", phoneNumber, e.getMessage());
        }
    }

    /**
     * Message job class for queue processing
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class MessageJob {
        private Long userId;
        private String message;
        private NotificationType type;
        private int retryCount;
        private LocalDateTime createdAt;
    }
}