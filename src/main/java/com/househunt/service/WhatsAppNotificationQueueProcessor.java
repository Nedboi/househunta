package com.househunt.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.NotificationLog;
import com.househunt.model.entity.WhatsAppNotification;
import com.househunt.model.entity.WhatsAppNotificationQueue;
import com.househunt.model.enums.NotificationStatus;
import com.househunt.model.enums.NotificationType;
import com.househunt.model.enums.WhatsAppDeliveryStatus;
import com.househunt.repository.NotificationLogRepository;
import com.househunt.repository.WhatsAppNotificationQueueRepository;
import com.househunt.repository.WhatsAppNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Durably processes the WhatsApp notification queue with exponential backoff.
 * Runs independently of request threads so core flows are never blocked.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(prefix = "whatsapp.queue", name = "processing.enabled", matchIfMissing = true)
public class WhatsAppNotificationQueueProcessor {

    private final WhatsAppNotificationQueueRepository queueRepository;
    private final WhatsAppNotificationRepository notificationRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final WhatsAppTemplateService templateService;
    private final WhatsAppService whatsAppService;
    private final ObjectMapper objectMapper;

    @Value("${whatsapp.max-retry-attempts:3}")
    private int maxRetries;

    @Value("${whatsapp.retry-delay-ms:1000}")
    private long baseRetryDelayMs;

    @Scheduled(fixedDelayString = "${whatsapp.queue.processing.interval-ms:1000}")
    public void processDue() {
        List<WhatsAppNotificationQueue> jobs;
        try {
            jobs = queueRepository.findTop50ByStatusAndAvailableAtLessThanEqualOrderByCreatedAtAsc(
                    "PENDING", LocalDateTime.now());
        } catch (Exception e) {
            log.debug("Queue read failed: {}", e.getMessage());
            return;
        }
        for (WhatsAppNotificationQueue job : jobs) {
            try {
                processOne(job);
            } catch (Exception e) {
                log.error("Error processing queue job {}: {}", job.getId(), e.getMessage());
            }
        }
    }

    @Transactional
    public void processOne(WhatsAppNotificationQueue job) {
        Map<String, String> params = parseParams(job.getMessageParameters());
        String body = templateService.render(job.getTemplateName(), params);
        if (body == null) {
            log.warn("Template {} not found for job {}", job.getTemplateName(), job.getId());
            fail(job, "Template not found: " + job.getTemplateName());
            return;
        }

        boolean ok;
        try {
            ok = whatsAppService.sendMessage(job.getRecipientUserId(), body, NotificationType.MESSAGE);
        } catch (Exception e) {
            ok = false;
            job.setLastError(e.getMessage());
        }

        if (ok) {
            notificationRepository.findByEventId(job.getEventId()).ifPresent(n -> {
                n.setDeliveryStatus(WhatsAppDeliveryStatus.SENT);
                n.setSentAt(LocalDateTime.now());
                notificationLogRepository.findTopByUserIdOrderByCreatedAtDesc(job.getRecipientUserId())
                        .ifPresent(l -> n.setWhatsappMessageId(l.getWhatsappMessageId()));
                notificationRepository.save(n);
            });
            queueRepository.delete(job);
            log.info("WhatsApp notification sent (job {})", job.getId());
        } else {
            retryOrFail(job);
        }
    }

    private void retryOrFail(WhatsAppNotificationQueue job) {
        job.setRetryCount(job.getRetryCount() + 1);
        if (job.getRetryCount() >= maxRetries) {
            fail(job, job.getLastError());
        } else {
            long delayMs = baseRetryDelayMs * (long) Math.pow(2, job.getRetryCount());
            job.setStatus("PENDING");
            job.setAvailableAt(LocalDateTime.now().plus(delayMs, java.time.temporal.ChronoUnit.MILLIS));
            queueRepository.save(job);
            log.warn("WhatsApp job {} failed; retry #{} in {}ms", job.getId(), job.getRetryCount(), delayMs);
        }
    }

    private void fail(WhatsAppNotificationQueue job, String error) {
        job.setStatus("FAILED");
        job.setLastError(error);
        queueRepository.save(job);
        notificationRepository.findByEventId(job.getEventId()).ifPresent(n -> {
            n.setDeliveryStatus(WhatsAppDeliveryStatus.FAILED);
            n.setLastError(error);
            n.setRetryCount(job.getRetryCount());
            notificationRepository.save(n);
        });
        log.error("WhatsApp job {} permanently failed: {}", job.getId(), error);
    }

    /** Admin-triggered retry of a failed notification. */
    @Transactional
    public void retry(WhatsAppNotification notification) {
        if (notification.getEventId() == null)
            return;
        WhatsAppNotificationQueue job = queueRepository.findByEventId(notification.getEventId())
                .orElseGet(() -> WhatsAppNotificationQueue.builder()
                        .eventId(notification.getEventId())
                        .recipientUserId(notification.getRecipientUserId())
                        .notificationType(notification.getNotificationType())
                        .templateName(notification.getTemplateName())
                        .messageParameters(notification.getMessageParameters())
                        .relatedPropertyId(notification.getRelatedPropertyId())
                        .relatedMatchId(notification.getRelatedMatchId())
                        .relatedInspectionId(notification.getRelatedInspectionId())
                        .retryCount(0)
                        .build());
        job.setStatus("PENDING");
        job.setAvailableAt(LocalDateTime.now());
        job.setLastError(null);
        queueRepository.save(job);

        notification.setDeliveryStatus(WhatsAppDeliveryStatus.QUEUED);
        notification.setLastError(null);
        notificationRepository.save(notification);
        log.info("Re-queued notification {} for retry", notification.getId());
    }

    private Map<String, String> parseParams(String json) {
        if (json == null || json.isBlank())
            return new HashMap<>();
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {
            });
        } catch (Exception e) {
            return new HashMap<>();
        }
    }
}