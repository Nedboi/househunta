package com.househunt.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published when a new appointment is requested by a tenant
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestedEvent {
    private Long appointmentId;
    private Long tenantId;
    private Long agentId;
    private Long propertyId;
    private String tenantName;
    private String agentName;
    private String propertyTitle;
    private LocalDateTime appointmentDateTime;
    private String message;
    private LocalDateTime timestamp;

    public static AppointmentRequestedEvent of(Long appointmentId, Long tenantId, Long agentId,
            Long propertyId, String tenantName, String agentName,
            String propertyTitle, LocalDateTime appointmentDateTime,
            String message) {
        return AppointmentRequestedEvent.builder()
                .appointmentId(appointmentId)
                .tenantId(tenantId)
                .agentId(agentId)
                .propertyId(propertyId)
                .tenantName(tenantName)
                .agentName(agentName)
                .propertyTitle(propertyTitle)
                .appointmentDateTime(appointmentDateTime)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}