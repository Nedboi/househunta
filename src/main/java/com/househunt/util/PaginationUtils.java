package com.househunt.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Pagination utility for validating and normalizing pagination parameters
 * Ensures pageSize is capped at maximum of 100
 */
@Component
@Slf4j
public class PaginationUtils {

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * Validate and normalize page size
     * 
     * @param pageSize requested page size
     * @return normalized page size (capped at 100)
     */
    public static int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        if (pageSize > MAX_PAGE_SIZE) {
            log.warn("Page size {} exceeds max {}, capping to {}", pageSize, MAX_PAGE_SIZE, MAX_PAGE_SIZE);
            return MAX_PAGE_SIZE;
        }
        return pageSize;
    }

    /**
     * Validate and normalize page number
     * 
     * @param page requested page number
     * @return normalized page number (minimum 0)
     */
    public static int normalizePage(Integer page) {
        if (page == null || page < 0) {
            return 0;
        }
        return page;
    }

    /**
     * Validate cursor-based request
     * 
     * @param cursor   the cursor string
     * @param pageSize the page size
     */
    public static void validateCursorRequest(String cursor, Integer pageSize) {
        if (pageSize != null && pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("Page size cannot exceed " + MAX_PAGE_SIZE);
        }
    }
}