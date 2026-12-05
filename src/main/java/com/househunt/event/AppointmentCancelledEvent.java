package com.househunt.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published when an appointment is cancelled
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentCancelledEvent {
    private Long appointmentId;
    private Long cancelledByUserId;
    private Long tenantId;
    private Long agentId;
    private Long propertyId;
    private String cancelledByName;
    private String tenantName;
    private String agentName;
    private String propertyTitle;
    private LocalDateTime appointmentDateTime;
    private String cancellationReason;
    private LocalDateTime timestamp;

    public static AppointmentCancelledEvent of(Long appointmentId, Long cancelledByUserId,
            Long tenantId, Long agentId, Long propertyId, String cancelledByName,
            String tenantName, String agentName, String propertyTitle,
            LocalDateTime appointmentDateTime, String cancellationReason) {
        return AppointmentCancelledEvent.builder()
                .appointmentId(appointmentId)
                .cancelledByUserId(cancelledByUserId)
                .tenantId(tenantId)
                .agentId(agentId)
                .propertyId(propertyId)
                .cancelledByName(cancelledByName)
                .tenantName(tenantName)
                .agentName(agentName)
                .propertyTitle(propertyTitle)
                .appointmentDateTime(appointmentDateTime)
                .cancellationReason(cancellationReason)
                .timestamp(LocalDateTime.now())
                .build();
    }
}