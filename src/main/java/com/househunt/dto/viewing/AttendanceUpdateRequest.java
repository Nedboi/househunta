package com.househunt.dto.viewing;

import com.househunt.model.enums.ViewingAttendanceStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request body for updating attendance for multiple participants of a session.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceUpdateRequest {

    @NotEmpty(message = "At least one attendance change is required")
    private List<AttendanceChange> changes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttendanceChange {
        @NotNull(message = "Renter ID is required")
        private Long renterId;

        @NotNull(message = "Attendance status is required")
        private ViewingAttendanceStatus status;
    }
}
