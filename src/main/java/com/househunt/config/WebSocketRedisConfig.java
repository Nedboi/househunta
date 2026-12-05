package com.househunt.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.messaging.simp.SimpMessageSendingOperations;

/**
 * WebSocket Redis Pub/Sub Configuration for Horizontal Scaling
 * 
 * Enables real-time message broadcasting across multiple server instances
 * When a message is sent on one server, it's broadcast to all servers via Redis
 */
@Configuration
@ConditionalOnProperty(name = "app.redis.pubsub.enabled", havingValue = "true", matchIfMissing = false)
@RequiredArgsConstructor
@Slf4j
public class WebSocketRedisConfig {

    public static final String CHAT_CHANNEL = "househunt:chat:messages";
    public static final String NOTIFICATION_CHANNEL = "househunt:notifications";
    public static final String PRESENCE_CHANNEL = "househunt:presence";

    /**
     * Redis message listener container for subscribing to channels
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter chatMessageAdapter,
            MessageListenerAdapter notificationMessageAdapter,
            MessageListenerAdapter presenceMessageAdapter) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);

        // Subscribe to chat messages channel
        container.addMessageListener(chatMessageAdapter, new ChannelTopic(CHAT_CHANNEL));

        // Subscribe to notifications channel
        container.addMessageListener(notificationMessageAdapter, new ChannelTopic(NOTIFICATION_CHANNEL));

        // Subscribe to presence channel
        container.addMessageListener(presenceMessageAdapter, new ChannelTopic(PRESENCE_CHANNEL));

        log.info("Redis WebSocket listeners configured for channels: {}, {}, {}",
                CHAT_CHANNEL, NOTIFICATION_CHANNEL, PRESENCE_CHANNEL);

        return container;
    }

    /**
     * Message listener adapter for chat messages
     */
    @Bean
    public MessageListenerAdapter chatMessageAdapter(ChatMessageSubscriber subscriber) {
        return new MessageListenerAdapter(subscriber, "handleMessage");
    }

    /**
     * Message listener adapter for notifications
     */
    @Bean
    public MessageListenerAdapter notificationMessageAdapter(NotificationMessageSubscriber subscriber) {
        return new MessageListenerAdapter(subscriber, "handleMessage");
    }

    /**
     * Message listener adapter for presence updates
     */
    @Bean
    public MessageListenerAdapter presenceMessageAdapter(PresenceMessageSubscriber subscriber) {
        return new MessageListenerAdapter(subscriber, "handleMessage");
    }

    /**
     * Chat message subscriber - broadcasts chat messages to WebSocket clients
     */
    @Configuration
    @RequiredArgsConstructor
    @Slf4j
    public static class ChatMessageSubscriber {

        private final SimpMessageSendingOperations messagingTemplate;

        public void handleMessage(String message) {
            try {
                // Parse message and broadcast to appropriate WebSocket topic
                // Message format: conversationId:senderId:content
                String[] parts = message.split(":", 3);
                if (parts.length == 3) {
                    String conversationId = parts[0];
                    messagingTemplate.convertAndSend("/topic/chat/" + conversationId, message);
                    log.debug("Broadcasted chat message to conversation: {}", conversationId);
                }
            } catch (Exception e) {
                log.error("Error processing chat message from Redis: {}", e.getMessage());
            }
        }
    }

    /**
     * Notification message subscriber - broadcasts notifications to WebSocket
     * clients
     */
    @Configuration
    @RequiredArgsConstructor
    @Slf4j
    public static class NotificationMessageSubscriber {

        private final SimpMessageSendingOperations messagingTemplate;

        public void handleMessage(String message) {
            try {
                // Parse notification and broadcast to user's topic
                // Message format: userId:notificationType:payload
                String[] parts = message.split(":", 3);
                if (parts.length >= 2) {
                    String userId = parts[0];
                    messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", message);
                    log.debug("Sent notification to user: {}", userId);
                }
            } catch (Exception e) {
                log.error("Error processing notification from Redis: {}", e.getMessage());
            }
        }
    }

    /**
     * Presence message subscriber - broadcasts user online/offline status
     */
    @Configuration
    @RequiredArgsConstructor
    @Slf4j
    public static class PresenceMessageSubscriber {

        private final SimpMessageSendingOperations messagingTemplate;

        public void handleMessage(String message) {
            try {
                // Broadcast presence update to all connected clients
                messagingTemplate.convertAndSend("/topic/presence", message);
                log.debug("Broadcasted presence update: {}", message);
            } catch (Exception e) {
                log.error("Error processing presence message from Redis: {}", e.getMessage());
            }
        }
    }
}