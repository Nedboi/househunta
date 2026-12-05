package com.househunt.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * Common pagination request parameters (API-09)
 * Includes server-side validation for max page size
 */
@Data
public class PaginationRequest {

    /**
     * Page number (0-indexed). Default: 0
     */
    @Min(value = 0, message = "Page number must be >= 0")
    private int page = 0;

    /**
     * Page size. Default: 20, Max: 100
     * FIX: Added @Max(100) validation (API-09)
     */
    @Min(value = 1, message = "Page size must be >= 1")
    @Max(value = 100, message = "Page size must be <= 100")
    private int pageSize = 20;

    /**
     * Sort field (optional)
     */
    private String sortBy;

    /**
     * Sort direction: ASC or DESC
     */
    private String sortDir = "ASC";
}