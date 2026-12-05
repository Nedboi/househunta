package com.househunt.listener;

import com.househunt.event.MessageSentEvent;
import com.househunt.model.enums.NotificationType;
import com.househunt.service.WhatsAppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Event listener for message sent events - sends WhatsApp notifications
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MessageListener {

    private final WhatsAppService whatsAppService;

    @Async
    @EventListener
    public void onMessageSent(MessageSentEvent event) {
        log.info("Processing message sent event for conversation ID: {}", event.getConversationId());

        // Create message preview (truncate if too long)
        String messagePreview = event.getMessage();
        if (messagePreview != null && messagePreview.length() > 100) {
            messagePreview = messagePreview.substring(0, 97) + "...";
        }

        // Message template for new message
        String notificationMessage = String.format(
                "📩 New Message from %s\n\n\"%s\"\n\nReply: https://househunt.app/chat?conversation=%d",
                event.getSenderName() != null ? event.getSenderName() : "Someone",
                messagePreview,
                event.getConversationId());

        // Send notification to receiver
        try {
            boolean notified = whatsAppService.sendMessage(
                    event.getReceiverId(),
                    notificationMessage,
                    NotificationType.MESSAGE);

            if (notified) {
                log.info("Successfully sent message notification to user {}", event.getReceiverId());
            } else {
                log.debug("Message notification not sent (user may not have opted in): {}", event.getReceiverId());
            }
        } catch (Exception e) {
            log.error("Failed to send message notification to user {}: {}", event.getReceiverId(), e.getMessage());
        }

        log.info("Completed processing message sent event for conversation ID: {}", event.getConversationId());
    }
}