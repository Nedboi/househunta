package com.househunt.service;

import com.househunt.event.AppointmentCancelledEvent;
import com.househunt.event.AppointmentConfirmedEvent;
import com.househunt.event.AppointmentRequestedEvent;
import com.househunt.event.AppointmentRescheduledEvent;
import com.househunt.event.MatchCreatedEvent;
import com.househunt.event.MessageSentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

/**
 * Service for publishing events to be handled by listeners
 * Includes retry mechanism and dead letter queue for failed events
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String DLQ_KEY = "event:dlq";
    private static final int MAX_RETRIES = 3;

    /**
     * Publish a match created event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishMatchCreated(Long landlordId, Long tenantId, Long matchId,
            String landlordName, String tenantName) {
        log.info("Publishing match created event for match ID: {}", matchId);

        try {
            String eventId = java.util.UUID.randomUUID().toString();
            MatchCreatedEvent event = MatchCreatedEvent.builder()
                    .eventId(eventId)
                    .landlordId(landlordId)
                    .tenantId(tenantId)
                    .matchId(matchId)
                    .landlordName(landlordName)
                    .tenantName(tenantName)
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish match created event: {}", e.getMessage());
            handleFailure("MATCH_CREATED", landlordId, tenantId, matchId, e);
            throw e;
        }
    }

    /**
     * Publish a message sent event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishMessageSent(Long senderId, Long receiverId, String message,
            Long conversationId, String senderName) {
        log.info("Publishing message sent event for conversation ID: {}", conversationId);

        try {
            MessageSentEvent event = MessageSentEvent.builder()
                    .senderId(senderId)
                    .receiverId(receiverId)
                    .message(message)
                    .conversationId(conversationId)
                    .senderName(senderName)
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish message sent event: {}", e.getMessage());
            handleFailure("MESSAGE_SENT", senderId, receiverId, conversationId, e);
            throw e;
        }
    }

    /**
     * Publish an appointment requested event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishAppointmentRequested(Long tenantId, Long agentId, Long appointmentId,
            String propertyTitle, String date, String time) {
        log.info("Publishing appointment requested event for appointment ID: {}", appointmentId);

        try {
            AppointmentRequestedEvent event = AppointmentRequestedEvent.builder()
                    .tenantId(tenantId)
                    .agentId(agentId)
                    .appointmentId(appointmentId)
                    .propertyTitle(propertyTitle)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish appointment requested event: {}", e.getMessage());
            handleFailure("APPOINTMENT_REQUESTED", tenantId, agentId, appointmentId, e);
            throw e;
        }
    }

    /**
     * Publish an appointment confirmed event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishAppointmentConfirmed(Long tenantId, Long agentId, Long appointmentId,
            String propertyTitle, String date, String time) {
        log.info("Publishing appointment confirmed event for appointment ID: {}", appointmentId);

        try {
            AppointmentConfirmedEvent event = AppointmentConfirmedEvent.builder()
                    .tenantId(tenantId)
                    .agentId(agentId)
                    .appointmentId(appointmentId)
                    .propertyTitle(propertyTitle)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish appointment confirmed event: {}", e.getMessage());
            handleFailure("APPOINTMENT_CONFIRMED", tenantId, agentId, appointmentId, e);
            throw e;
        }
    }

    /**
     * Publish an appointment cancelled event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishAppointmentCancelled(Long userId, Long recipientId, Long appointmentId,
            String propertyTitle, String reason) {
        log.info("Publishing appointment cancelled event for appointment ID: {}", appointmentId);

        try {
            AppointmentCancelledEvent event = AppointmentCancelledEvent.builder()
                    .cancelledByUserId(userId)
                    .appointmentId(appointmentId)
                    .propertyTitle(propertyTitle)
                    .cancellationReason(reason)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish appointment cancelled event: {}", e.getMessage());
            handleFailure("APPOINTMENT_CANCELLED", userId, recipientId, appointmentId, e);
            throw e;
        }
    }

    /**
     * Publish an appointment rescheduled event
     */
    @Retryable(retryFor = Exception.class, maxAttempts = MAX_RETRIES, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void publishAppointmentRescheduled(Long userId, Long recipientId, Long appointmentId,
            String propertyTitle, String newDate, String newTime, String reason) {
        log.info("Publishing appointment rescheduled event for appointment ID: {}", appointmentId);

        try {
            AppointmentRescheduledEvent event = AppointmentRescheduledEvent.builder()
                    .rescheduledByUserId(userId)
                    .originalAppointmentId(appointmentId)
                    .propertyTitle(propertyTitle)
                    .rescheduleReason(reason)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            applicationEventPublisher.publishEvent(event);
        } catch (Exception e) {
            log.error("Failed to publish appointment rescheduled event: {}", e.getMessage());
            handleFailure("APPOINTMENT_RESCHEDULED", userId, recipientId, appointmentId, e);
            throw e;
        }
    }

    /**
     * Handle failed events by storing them in dead letter queue
     */
    private void handleFailure(String eventType, Long sourceId, Long targetId, Long referenceId, Exception e) {
        try {
            var failedEvent = java.util.Map.of(
                    "eventType", eventType,
                    "sourceId", sourceId,
                    "targetId", targetId,
                    "referenceId", referenceId,
                    "error", e.getMessage(),
                    "timestamp", java.time.Instant.now().toString());
            redisTemplate.opsForList().rightPush(DLQ_KEY, failedEvent);
            log.warn("Event added to DLQ: {} - reference: {}", eventType, referenceId);
        } catch (Exception ex) {
            log.error("Failed to add event to DLQ: {}", ex.getMessage());
        }
    }
}
