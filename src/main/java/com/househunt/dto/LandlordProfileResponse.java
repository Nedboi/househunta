package com.househunt.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Response DTO for landlord profile (tenant view)
 * High: No trust building mechanism existed
 */
@Data
@Builder
public class LandlordProfileResponse {
    private Long landlordId;
    private String firstName;
    private String lastName;
    private LocalDateTime memberSince;
    private Integer totalProperties;
    private Boolean verified;
}