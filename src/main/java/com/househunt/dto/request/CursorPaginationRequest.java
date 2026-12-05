package com.househunt.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * Cursor-based pagination request parameters (API-08)
 * Uses cursor instead of offset for stable pagination
 */
@Data
public class CursorPaginationRequest {

    /**
     * Cursor string from previous response
     */
    private String cursor;

    /**
     * Page size. Default: 20, Max: 100
     * FIX: Added @Max(100) validation (API-09)
     */
    @Min(value = 1, message = "Page size must be >= 1")
    @Max(value = 100, message = "Page size must be <= 100")
    private int pageSize = 20;

    /**
     * Sort field - should be a timestamp field like "createdAt"
     */
    private String sortBy = "createdAt";

    /**
     * Sort direction: ASC or DESC
     */
    private String sortDir = "DESC";
}