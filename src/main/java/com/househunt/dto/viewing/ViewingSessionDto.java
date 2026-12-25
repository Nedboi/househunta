package com.househunt.dto.viewing;

import com.househunt.model.entity.ViewingSession;
import com.househunt.model.enums.ViewingSessionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for a viewing session, including live registration counters.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViewingSessionDto {

    private Long id;

    private Long propertyId;

    private String propertyTitle;

    private String propertyAddress;

    private Long agentId;

    private String agentName;

    private LocalDate scheduledDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private String meetingLocation;

    private String instructions;

    private Integer capacity;

    private ViewingSessionStatus status;

    private int registeredCount;

    private int availableSpaces;

    /**
     * Build a DTO from a session and its confirmed registration count.
     * When no capacity is configured, availableSpaces is -1.
     */
    public static ViewingSessionDto from(ViewingSession session, int registeredCount) {
        ViewingSessionDto dto = ViewingSessionDto.builder()
                .id(session.getId())
                .propertyId(session.getProperty() != null ? session.getProperty().getId() : null)
                .propertyTitle(session.getProperty() != null ? session.getProperty().getTitle() : null)
                .propertyAddress(session.getProperty() != null
                        ? session.getProperty().getAddressLine1()
                        : null)
                .agentId(session.getAgent() != null ? session.getAgent().getId() : null)
                .agentName(session.getAgent() != null ? session.getAgent().getFullName() : null)
                .scheduledDate(session.getScheduledDate())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .meetingLocation(session.getMeetingLocation())
                .instructions(session.getInstructions())
                .capacity(session.getCapacity())
                .status(session.getStatus())
                .registeredCount(registeredCount)
                .build();
        if (dto.propertyAddress == null && dto.propertyTitle != null) {
            dto.propertyAddress = dto.propertyTitle;
        }
        dto.setAvailableSpaces(dto.capacity == null ? -1 : dto.capacity - registeredCount);
        return dto;
    }
}
