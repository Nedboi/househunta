package com.househunt.dto;

import lombok.Data;

/**
 * Request DTO for reporting a property or user
 */
@Data
public class ReportRequest {
    private String reason;
    private String details;
}