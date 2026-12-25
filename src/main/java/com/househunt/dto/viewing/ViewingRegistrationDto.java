package com.househunt.dto.viewing;

import com.househunt.model.entity.ViewingRegistration;
import com.househunt.model.enums.ViewingAttendanceStatus;
import com.househunt.model.enums.ViewingRegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * DTO for a viewing registration (booking), including session and renter details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViewingRegistrationDto {

    private Long id;

    private Long sessionId;

    private Long propertyId;

    private String propertyTitle;

    private String propertyAddress;

    private Long agentId;

    private String agentName;

    private LocalDate scheduledDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private Long renterId;

    private String renterName;

    private String renterEmail;

    private ViewingRegistrationStatus registrationStatus;

    private ViewingAttendanceStatus attendanceStatus;

    private int registeredCount;

    private int availableSpaces;

    private LocalDateTime registeredAt;

    private boolean cancelled;

    /**
     * Build a DTO from a registration with its session and renter resolved.
     */
    public static ViewingRegistrationDto from(ViewingRegistration registration) {
        if (registration == null || registration.getRenter() == null || registration.getViewingSession() == null) {
            return null;
        }
        ViewingRegistrationDto dto = ViewingRegistrationDto.builder()
                .id(registration.getId())
                .sessionId(registration.getViewingSession().getId())
                .propertyId(registration.getViewingSession().getProperty() != null
                        ? registration.getViewingSession().getProperty().getId() : null)
                .propertyTitle(registration.getViewingSession().getProperty() != null
                        ? registration.getViewingSession().getProperty().getTitle() : null)
                .propertyAddress(registration.getViewingSession().getProperty() != null
                        ? registration.getViewingSession().getProperty().getAddressLine1() : null)
                .agentId(registration.getViewingSession().getAgent() != null
                        ? registration.getViewingSession().getAgent().getId() : null)
                .agentName(registration.getViewingSession().getAgent() != null
                        ? registration.getViewingSession().getAgent().getFullName() : null)
                .scheduledDate(registration.getViewingSession().getScheduledDate())
                .startTime(registration.getViewingSession().getStartTime())
                .endTime(registration.getViewingSession().getEndTime())
                .renterId(registration.getRenter() != null ? registration.getRenter().getId() : null)
                .renterName(registration.getRenter() != null ? registration.getRenter().getEmail() : null)
                .renterEmail(registration.getRenter() != null ? registration.getRenter().getEmail() : null)
                .registrationStatus(registration.getRegistrationStatus())
                .attendanceStatus(registration.getAttendanceStatus())
                .registeredAt(registration.getRegisteredAt())
                .cancelled(registration.isCancelled())
                .build();
        return dto;
    }
}
