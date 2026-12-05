package com.househunt.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Event published when an appointment is confirmed by an agent
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentConfirmedEvent {
    private Long appointmentId;
    private Long tenantId;
    private Long agentId;
    private Long propertyId;
    private String tenantName;
    private String agentName;
    private String propertyTitle;
    private LocalDateTime appointmentDateTime;
    private String confirmationMessage;
    private LocalDateTime timestamp;

    public static AppointmentConfirmedEvent of(Long appointmentId, Long tenantId, Long agentId,
            Long propertyId, String tenantName, String agentName,
            String propertyTitle, LocalDateTime appointmentDateTime,
            String confirmationMessage) {
        return AppointmentConfirmedEvent.builder()
                .appointmentId(appointmentId)
                .tenantId(tenantId)
                .agentId(agentId)
                .propertyId(propertyId)
                .tenantName(tenantName)
                .agentName(agentName)
                .propertyTitle(propertyTitle)
                .appointmentDateTime(appointmentDateTime)
                .confirmationMessage(confirmationMessage)
                .timestamp(LocalDateTime.now())
                .build();
    }
}