package com.househunt.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyApplicationRequest {

    @NotNull(message = "Move-in date is required")
    @FutureOrPresent(message = "Move-in date must be today or in the future")
    private LocalDate moveInDate;

    @NotNull(message = "Lease duration is required")
    @Min(value = 1, message = "Lease duration must be at least 1 month")
    @Max(value = 60, message = "Lease duration cannot exceed 60 months")
    private Integer leaseDurationMonths;

    @Size(max = 2000, message = "Message must not exceed 2000 characters")
    private String message;

    private Long propertyId;
}
