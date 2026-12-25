package com.househunt.service;

import com.househunt.dto.swipe.SwipeQueueResponse;
import com.househunt.model.entity.Property;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket Notification Service
 * 
 * Handles real-time notifications for swipe events:
 * - New matches
 * - Queue updates
 * - Swipe status changes
 * 
 * Uses Redis pub/sub for distributed messaging across multiple server
 * instances.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotificationService {

        private final SimpMessagingTemplate messagingTemplate;
        private final RedisTemplate<String, Object> redisTemplate;

        private static final String MATCH_NOTIFICATION_TOPIC = "notifications:matches";

        /**
         * Send a notification to a specific user about a new match
         */
        public void notifyNewMatch(Long userId, Long matchId) {
                log.info("Sending new match notification to user: {}, match: {}", userId, matchId);

                var notification = java.util.Map.of(
                                "type", "NEW_MATCH",
                                "matchId", matchId,
                                "timestamp", java.time.Instant.now().toString());

                // Send via WebSocket
                messagingTemplate.convertAndSendToUser(
                                userId.toString(),
                                "/queue/matches",
                                notification);

                // Publish to Redis for distributed messaging across instances
                try {
                        redisTemplate.convertAndSend(MATCH_NOTIFICATION_TOPIC,
                                        java.util.Map.of("userId", userId.toString(), "data", notification));
                } catch (Exception e) {
                        log.warn("Failed to publish to Redis, WebSocket notification sent: {}", e.getMessage());
                }
        }

        /**
         * Broadcast a swipe queue update to all subscribers
         */
        public void broadcastQueueUpdate(Long landlordId, SwipeQueueResponse response) {
                log.info("Broadcasting queue update to landlord: {}", landlordId);

                messagingTemplate.convertAndSend(
                                "/topic/swipe/queue/" + landlordId,
                                java.util.Map.of(
                                                "type", "QUEUE_UPDATE",
                                                "candidates",
                                                response.getCandidates() != null ? response.getCandidates().size() : 0,
                                                "totalItems",
                                                response.getPagination() != null
                                                                ? response.getPagination().getTotalItems()
                                                                : 0,
                                                "timestamp", java.time.Instant.now().toString()));
        }

        /**
         * Notify a user about a swipe action (like/pass) status
         */
        public void notifySwipeStatus(Long userId, Long propertyId, String status) {
                log.info("Sending swipe status notification to user: {}, property: {}, status: {}",
                                userId, propertyId, status);

                messagingTemplate.convertAndSendToUser(
                                userId.toString(),
                                "/queue/swipes",
                                java.util.Map.of(
                                                "type", "SWIPE_STATUS",
                                                "propertyId", propertyId,
                                                "status", status,
                                                "timestamp", java.time.Instant.now().toString()));
        }

        /**
         * Send a property alert notification to a tenant when a matching property is
         * posted
         */
        public void sendPropertyAlert(Long tenantId, Property property) {
                log.info("Sending property alert to tenant: {} for property: {} - {}",
                                tenantId, property.getId(), property.getTitle());

                messagingTemplate.convertAndSendToUser(
                                tenantId.toString(),
                                "/queue/property-alerts",
                                java.util.Map.of(
                                                "type", "NEW_PROPERTY_ALERT",
                                                "propertyId", property.getId(),
                                                "title", property.getTitle(),
                                                "city", property.getCity(),
                                                "state", property.getState(),
                                                "rentAmount", property.getRentAmount(),
                                                "bedrooms", property.getBedrooms(),
                                                "bathrooms", property.getBathrooms(),
                                                "timestamp", java.time.Instant.now().toString()));

                // Publish to Redis for distributed messaging across instances
                try {
                        redisTemplate.convertAndSend("notifications:property-alerts",
                                        java.util.Map.of(
                                                        "tenantId", tenantId.toString(),
                                                        "propertyId", property.getId().toString(),
                                                        "title", property.getTitle()));
                } catch (Exception e) {
                        log.warn("Failed to publish property alert to Redis: {}", e.getMessage());
                }
        }

        /**
         * Broadcast a new tenant application to landlords with matching preferences
         */
        public void broadcastNewApplication(Long landlordId, Long tenantId, Long propertyId) {
                log.info("Broadcasting new application to landlord: {}, tenant: {}, property: {}",
                                landlordId, tenantId, propertyId);

                messagingTemplate.convertAndSend(
                                "/topic/swipe/applications",
                                java.util.Map.of(
                                                "type", "NEW_APPLICATION",
                                                "landlordId", landlordId,
                                                "tenantId", tenantId,
                                                "propertyId", propertyId,
                                                "timestamp", java.time.Instant.now().toString()));
        }

        /**
         * Send a custom notification payload to a specific user via the
         * per-user /queue/notifications destination.
         */
        public void sendToUser(Long userId, String type, java.util.Map<String, Object> data) {
                log.info("Sending custom notification to user: {}, type: {}", userId, type);
                java.util.Map<String, Object> payload = new java.util.HashMap<>();
                payload.put("type", type);
                payload.putAll(data != null ? data : java.util.Map.of());
                payload.put("timestamp", java.time.Instant.now().toString());
                try {
                        messagingTemplate.convertAndSendToUser(
                                        userId.toString(),
                                        "/queue/notifications",
                                        payload);
                } catch (Exception e) {
                        log.warn("Failed to send WebSocket notification to user {}: {}", userId, e.getMessage());
                }
        }
}