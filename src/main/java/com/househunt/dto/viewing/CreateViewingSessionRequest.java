package com.househunt.dto.viewing;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request used by agents (and admins creating a session on behalf of an agent)
 * to create a group viewing session.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateViewingSessionRequest {

    @NotNull(message = "Property ID is required")
    private Long propertyId;

    private Long agentId;

    @NotNull(message = "Scheduled date is required")
    @Future(message = "Scheduled date must be in the future")
    private LocalDate scheduledDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    @Size(max = 500)
    private String meetingLocation;

    @Size(max = 2000)
    private String instructions;

    /**
     * Cross-field validation: end time must be after start time.
     */
    @AssertTrue(message = "End time must be after start time")
    public boolean isValidTimeRange() {
        return startTime == null || endTime == null || startTime.isBefore(endTime);
    }
}
