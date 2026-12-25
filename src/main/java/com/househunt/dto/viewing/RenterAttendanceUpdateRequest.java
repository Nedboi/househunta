package com.househunt.dto.viewing;

import com.househunt.model.enums.ViewingAttendanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request body for a renter confirming their own attendance for a
 * viewing session (only allowed after the session has ended).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenterAttendanceUpdateRequest {

    @NotNull(message = "Attendance status is required")
    private ViewingAttendanceStatus status;
}
