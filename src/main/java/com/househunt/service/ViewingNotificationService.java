package com.househunt.service;

import com.househunt.model.entity.NotificationLog;
import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.NotificationStatus;
import com.househunt.model.enums.NotificationType;
import com.househunt.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Notification integration for group viewing / pool viewing events.
 * Sends in-app (WebSocket per-user queue), WhatsApp (via the existing
 * WhatsAppService queue) and records NotificationLog entries.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ViewingNotificationService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private final WebSocketNotificationService webSocketNotificationService;
    private final WhatsAppService whatsappService;
    private final NotificationLogRepository notificationLogRepository;

    // ------------------------------------------------------------------
    // Renter events
    // ------------------------------------------------------------------

    public void notifyRenterJoined(Long renterId, ViewingSession session, int registeredCount) {
        if (renterId == null || session == null) {
            return;
        }
        String date = session.getScheduledDate() != null ? session.getScheduledDate().format(DATE_FORMAT) : "";
        String time = session.getStartTime() != null ? session.getStartTime().format(TIME_FORMAT) : "";
        String message = "You're booked! You've successfully joined the property viewing scheduled for "
                + date + " at " + time + ".";
        notifyUser(renterId, "Viewing booked", message);
    }

    public void notifyRenterLeft(Long renterId, ViewingSession session) {
        if (renterId == null || session == null) {
            return;
        }
        String date = session.getScheduledDate() != null ? session.getScheduledDate().format(DATE_FORMAT) : "";
        String time = session.getStartTime() != null ? session.getStartTime().format(TIME_FORMAT) : "";
        String message = "You've cancelled your participation in the property viewing scheduled for "
                + date + " at " + time + ".";
        notifyUser(renterId, "Booking cancelled", message);
    }

    // ------------------------------------------------------------------
    // Agent events
    // ------------------------------------------------------------------

    public void notifyAgentNewRegistration(Long agentUserId, ViewingSession session, int registeredCount) {
        if (agentUserId == null || session == null) {
            return;
        }
        String date = session.getScheduledDate() != null ? session.getScheduledDate().format(DATE_FORMAT) : "";
        String time = session.getStartTime() != null ? session.getStartTime().format(TIME_FORMAT) : "";
        String propertyTitle = session.getProperty() != null ? session.getProperty().getTitle() : "property";
        String message;
        if (session.getCapacity() != null && registeredCount >= session.getCapacity()) {
            message = "New viewing registration! The viewing is now full for " + propertyTitle
                    + " on " + date + " at " + time + ".";
        } else {
            message = "New viewing registration! " + (registeredCount - 1) + " additional renter(s) have joined your "
                    + propertyTitle + " viewing on " + date + " at " + time
                    + ". Total registered: " + registeredCount + ".";
        }
        notifyUser(agentUserId, "New viewing registration", message);
    }

    public void notifyAgentRenterCancelled(Long agentUserId, ViewingSession session, int remaining) {
        if (agentUserId == null || session == null) {
            return;
        }
        String date = session.getScheduledDate() != null ? session.getScheduledDate().format(DATE_FORMAT) : "";
        String time = session.getStartTime() != null ? session.getStartTime().format(TIME_FORMAT) : "";
        String propertyTitle = session.getProperty() != null ? session.getProperty().getTitle() : "property";
        String message = "A renter has cancelled participation for your " + propertyTitle
                + " viewing on " + date + " at " + time
                + ". Remaining registered: " + remaining + ".";
        notifyUser(agentUserId, "Renter cancellation", message);
    }

    public void notifySessionCancelled(ViewingSession session, List<Long> renterIds) {
        if (session == null) {
            return;
        }
        String date = session.getScheduledDate() != null ? session.getScheduledDate().format(DATE_FORMAT) : "";
        String time = session.getStartTime() != null ? session.getStartTime().format(TIME_FORMAT) : "";
        String propertyTitle = session.getProperty() != null ? session.getProperty().getTitle() : "property";
        String message = "The property viewing for " + propertyTitle + " on " + date + " at " + time
                + " has been cancelled.";
        if (session.getAgent() != null && session.getAgent().getUser() != null) {
            notifyUser(session.getAgent().getUser().getId(), "Session cancelled", message);
        }
        for (Long renterId : renterIds) {
            notifyUser(renterId, "Viewing cancelled", message);
        }
    }

    public void notifySessionEdited(ViewingSession session, List<Long> renterIds) {
        if (session == null) {
            return;
        }
        String message = "The property viewing for "
                + (session.getProperty() != null ? session.getProperty().getTitle() : "property")
                + " has been updated. Please check the new date, time or location.";
        if (session.getAgent() != null && session.getAgent().getUser() != null) {
            notifyUser(session.getAgent().getUser().getId(), "Session updated", message);
        }
        for (Long renterId : renterIds) {
            notifyUser(renterId, "Viewing session updated", message);
        }
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private void notifyUser(Long userId, String title, String message) {
        if (userId == null || userId <= 0) {
            return;
        }
        // In-app (WebSocket user queue destination).
        try {
            java.util.Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("title", title);
            payload.put("message", message);
            webSocketNotificationService.sendToUser(userId, "VIEWING_NOTIFICATION", payload);
        } catch (Exception e) {
            log.debug("WebSocket notification skipped for user {}: {}", userId, e.getMessage());
        }
        // Durable in-app log.
        NotificationLog notificationLog = NotificationLog.builder()
                .userId(userId)
                .type(NotificationType.MESSAGE)
                .status(NotificationStatus.SENT)
                .payload(message)
                .build();
        notificationLogRepository.save(notificationLog);
        // WhatsApp channel via the existing queue infrastructure.
        try {
            whatsappService.sendMessageAsync(userId, message, NotificationType.MESSAGE);
        } catch (Exception e) {
            log.debug("WhatsApp notification skipped for user {}: {}", userId, e.getMessage());
        }
    }
}
