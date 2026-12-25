package com.househunt.dto.viewing;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Request used to edit an existing viewing session.
 * All fields are optional; only the provided fields are updated.
 * agentId, when set, reassigns the session to another agent.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateViewingSessionRequest {

    private LocalDate scheduledDate;

    private LocalTime startTime;

    private LocalTime endTime;

    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    private Long agentId;

    @Size(max = 500)
    private String meetingLocation;

    @Size(max = 500)
    private String instructions;

    /**
     * Cross-field validation: when both times are provided, end must be after start.
     */
    @AssertTrue(message = "End time must be after start time")
    public boolean isValidTimeRange() {
        if (startTime == null || endTime == null) {
            return true;
        }
        return startTime.isBefore(endTime);
    }
}
