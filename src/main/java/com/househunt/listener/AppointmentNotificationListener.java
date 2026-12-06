package com.househunt.listener;

import com.househunt.event.AppointmentCancelledEvent;
import com.househunt.event.AppointmentConfirmedEvent;
import com.househunt.event.AppointmentRequestedEvent;
import com.househunt.event.AppointmentRescheduledEvent;
import com.househunt.model.entity.Appointment;
import com.househunt.model.enums.WhatsAppNotificationType;
import com.househunt.repository.AppointmentRepository;
import com.househunt.service.WhatsAppNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Bridges inspection (appointment) events to the central WhatsApp engine.
 * Runs after commit and asynchronously so booking is never blocked.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AppointmentNotificationListener {

    private final AppointmentRepository appointmentRepository;
    private final WhatsAppNotificationService notificationService;

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("hh:mm a");

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRequested(AppointmentRequestedEvent e) {
        Appointment a = appointmentRepository.findById(e.getAppointmentId()).orElse(null);
        if (a == null)
            return;
        Long propertyId = a.getProperty() != null ? a.getProperty().getId() : null;
        Long agentUserId = (a.getAgent() != null && a.getAgent().getUser() != null)
                ? a.getAgent().getUser().getId() : null;
        String date = a.getAppointmentDate() != null ? a.getAppointmentDate().format(DATE) : "";
        String time = a.getStartTime() != null ? a.getStartTime().format(TIME) : "";

        Map<String, String> ownerVars = baseVars(a, propertyId);
        ownerVars.put("inspection_date", date);
        ownerVars.put("inspection_time", time);
        for (Long recipient : unique(agentUserId, a.getTenant() != null ? a.getTenant().getId() : null)) {
            notificationService.notify(WhatsAppNotificationType.INSPECTION_REQUESTED, recipient,
                    "inspection_requested_owner", ownerVars, propertyId, null, a.getId());
        }
        Map<String, String> tenantVars = baseVars(a, propertyId);
        tenantVars.put("inspection_date", date);
        tenantVars.put("inspection_time", time);
        if (a.getTenant() != null) {
            notificationService.notify(WhatsAppNotificationType.INSPECTION_REQUESTED, a.getTenant().getId(),
                    "inspection_requested_tenant", tenantVars, propertyId, null, a.getId());
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onConfirmed(AppointmentConfirmedEvent e) {
        Appointment a = appointmentRepository.findById(e.getAppointmentId()).orElse(null);
        if (a == null)
            return;
        Long propertyId = a.getProperty() != null ? a.getProperty().getId() : null;
        notifyBoth(a, propertyId, "inspection_confirmed", WhatsAppNotificationType.INSPECTION_CONFIRMED);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onCancelled(AppointmentCancelledEvent e) {
        Appointment a = appointmentRepository.findById(e.getAppointmentId()).orElse(null);
        if (a == null)
            return;
        Long propertyId = a.getProperty() != null ? a.getProperty().getId() : null;
        notifyBoth(a, propertyId, "inspection_cancelled", WhatsAppNotificationType.INSPECTION_CANCELLED);
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRescheduled(AppointmentRescheduledEvent e) {
        Appointment a = appointmentRepository.findById(e.getOriginalAppointmentId()).orElse(null);
        if (a == null)
            return;
        Long propertyId = a.getProperty() != null ? a.getProperty().getId() : null;
        notifyBoth(a, propertyId, "inspection_rescheduled", WhatsAppNotificationType.INSPECTION_RESCHEDULED);
    }

    private void notifyBoth(Appointment a, Long propertyId, String template, WhatsAppNotificationType type) {
        Map<String, String> vars = baseVars(a, propertyId);
        if (a.getAppointmentDate() != null)
            vars.put("inspection_date", a.getAppointmentDate().format(DATE));
        if (a.getStartTime() != null)
            vars.put("inspection_time", a.getStartTime().format(TIME));
        Long agentUserId = (a.getAgent() != null && a.getAgent().getUser() != null)
                ? a.getAgent().getUser().getId() : null;
        Long tenantId = a.getTenant() != null ? a.getTenant().getId() : null;
        for (Long recipient : unique(agentUserId, tenantId)) {
            notificationService.notify(type, recipient, template, vars, propertyId, null, a.getId());
        }
    }

    private Map<String, String> baseVars(Appointment a, Long propertyId) {
        Map<String, String> vars = new HashMap<>();
        vars.put("property_name", a.getProperty() != null ? a.getProperty().getTitle() : "");
        return vars;
    }

    private java.util.Set<Long> unique(Long a, Long b) {
        java.util.Set<Long> set = new java.util.LinkedHashSet<>();
        if (a != null)
            set.add(a);
        if (b != null)
            set.add(b);
        return set;
    }
}