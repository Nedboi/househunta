package com.househunt.scheduler;

import com.househunt.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled task for processing WhatsApp message queues
 * Handles async message delivery with retry mechanism
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "whatsapp.queue.processing.enabled", havingValue = "true", matchIfMissing = true)
public class WhatsAppQueueScheduler {

    private final WhatsAppService whatsAppService;

    /**
     * Process main message queue every second
     * Picks up messages from queue and sends them
     */
    @Scheduled(fixedDelayString = "${whatsapp.queue.processing.interval-ms:1000}")
    public void processMessageQueue() {
        try {
            whatsAppService.processMessageQueue();
        } catch (Exception e) {
            log.error("Error in WhatsApp queue scheduler: {}", e.getMessage(), e);
        }
    }

    /**
     * Process retry queue every 5 seconds
     * Handles failed messages with exponential backoff
     */
    @Scheduled(fixedDelay = 5000)
    public void processRetryQueue() {
        try {
            whatsAppService.processRetryQueue();
        } catch (Exception e) {
            log.error("Error in WhatsApp retry queue scheduler: {}", e.getMessage(), e);
        }
    }
}