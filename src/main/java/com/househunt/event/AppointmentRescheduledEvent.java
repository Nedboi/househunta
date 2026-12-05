package com.househunt.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published when an appointment is rescheduled
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRescheduledEvent {
    private Long originalAppointmentId;
    private Long newAppointmentId;
    private Long rescheduledByUserId;
    private Long tenantId;
    private Long agentId;
    private Long propertyId;
    private String rescheduledByName;
    private String tenantName;
    private String agentName;
    private String propertyTitle;
    private LocalDateTime originalDateTime;
    private LocalDateTime newDateTime;
    private String rescheduleReason;
    private LocalDateTime timestamp;

    public static AppointmentRescheduledEvent of(Long originalAppointmentId, Long newAppointmentId,
            Long rescheduledByUserId, Long tenantId, Long agentId, Long propertyId,
            String rescheduledByName, String tenantName, String agentName, String propertyTitle,
            LocalDateTime originalDateTime, LocalDateTime newDateTime, String rescheduleReason) {
        return AppointmentRescheduledEvent.builder()
                .originalAppointmentId(originalAppointmentId)
                .newAppointmentId(newAppointmentId)
                .rescheduledByUserId(rescheduledByUserId)
                .tenantId(tenantId)
                .agentId(agentId)
                .propertyId(propertyId)
                .rescheduledByName(rescheduledByName)
                .tenantName(tenantName)
                .agentName(agentName)
                .propertyTitle(propertyTitle)
                .originalDateTime(originalDateTime)
                .newDateTime(newDateTime)
                .rescheduleReason(rescheduleReason)
                .timestamp(LocalDateTime.now())
                .build();
    }
}