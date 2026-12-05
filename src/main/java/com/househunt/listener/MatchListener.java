package com.househunt.listener;

import com.househunt.event.MatchCreatedEvent;
import com.househunt.model.enums.NotificationType;
import com.househunt.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Event listener for match created events - sends WhatsApp notifications
 * 
 * FIX BL-15: Changed to @TransactionalEventListener to ensure event is
 * published
 * AFTER the transaction that created the match is committed. This prevents
 * notifications from being sent for rolled-back transactions.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MatchListener {

    private final WhatsAppService whatsAppService;

    /**
     * FIX BL-15: Use AFTER_COMMIT phase to ensure DB transaction is committed
     * This prevents notification for rolled-back matches
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchCreated(MatchCreatedEvent event) {
        log.info("Processing match created event for match ID: {}", event.getMatchId());

        // FIX BL-14: Check for event idempotency - skip if already processed
        String eventId = event.getEventId();
        if (eventId != null && isEventProcessed(eventId)) {
            log.warn("Skipping duplicate event: {}", eventId);
            return;
        }

        // Message template for new match
        String landlordMessage = String.format(
                "🎉 New Match!\n\n%s is interested in your property. Open the app to start chatting.\n\nhttps://househunt.app/chat?match=%d",
                event.getTenantName() != null ? event.getTenantName() : "A tenant",
                event.getMatchId());

        String tenantMessage = String.format(
                "🎉 New Match!\n\n%s wants to connect with you. Check out their property!\n\nhttps://househunt.app/chat?match=%d",
                event.getLandlordName() != null ? event.getLandlordName() : "A landlord",
                event.getMatchId());

        // Send notification to landlord
        try {
            boolean landlordNotified = whatsAppService.sendMessage(
                    event.getLandlordId(),
                    landlordMessage,
                    NotificationType.MATCH);
            log.debug("Landlord {} notification status: {}", event.getLandlordId(), landlordNotified);
        } catch (Exception e) {
            log.error("Failed to send match notification to landlord {}: {}", event.getLandlordId(), e.getMessage());
        }

        // Send notification to tenant
        try {
            boolean tenantNotified = whatsAppService.sendMessage(
                    event.getTenantId(),
                    tenantMessage,
                    NotificationType.MATCH);
            log.debug("Tenant {} notification status: {}", event.getTenantId(), tenantNotified);
        } catch (Exception e) {
            log.error("Failed to send match notification to tenant {}: {}", event.getTenantId(), e.getMessage());
        }

        // FIX BL-14: Mark event as processed
        markEventProcessed(eventId);

        log.info("Completed processing match created event for match ID: {}", event.getMatchId());
    }

    /**
     * FIX BL-14: Check if event was already processed
     * Uses in-memory cache - in production, use Redis
     */
    private boolean isEventProcessed(String eventId) {
        // Simple in-memory deduplication
        // In production, use Redis with TTL
        return processedEvents.contains(eventId);
    }

    /**
     * FIX BL-14: Mark event as processed
     */
    private void markEventProcessed(String eventId) {
        processedEvents.add(eventId);
    }

    // In-memory store for processed events (should be Redis in production)
    private final java.util.Set<String> processedEvents = java.util.concurrent.ConcurrentHashMap.newKeySet();
}