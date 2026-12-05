package com.househunt.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket Configuration for Real-time Swipe Updates
 * 
 * FIX: Added Redis-based message broker for horizontal scaling
 * This enables multiple server instances to handle WebSocket connections
 * - /topic/swipe - broadcasts swipe updates to all subscribers across all
 * instances
 * - /user/queue/swipe - sends personalized updates to specific users
 * 
 * Requires Redis to be configured for pub/sub to work across instances.
 */
@Configuration
@EnableWebSocketMessageBroker
@Slf4j
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Override
    public void configureMessageBroker(@NonNull MessageBrokerRegistry config) {
        // Use simple in-memory broker (Redis pub/sub handled separately in WebSocketRedisConfig)
        config.enableSimpleBroker("/topic", "/queue");

        // Prefix for messages from clients
        config.setApplicationDestinationPrefixes("/app");

        // Prefix for user-specific messages
        config.setUserDestinationPrefix("/user");

        log.info("WebSocket simple broker configured with /topic and /queue prefixes");
    }

    @Override
    public void registerStompEndpoints(@NonNull StompEndpointRegistry registry) {
        // WebSocket endpoint with SockJS fallback
        registry.addEndpoint("/ws/swipe")
                .setAllowedOriginPatterns("*")
                .withSockJS();

        // Also allow raw WebSocket connections (no SockJS)
        registry.addEndpoint("/ws/swipe")
                .setAllowedOriginPatterns("*");

        log.info("WebSocket STOMP endpoints registered: /ws/swipe");
    }
}