package com.househunt.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standardized API Response wrapper
 * 
 * Provides consistent response format across all API endpoints.
 * Supports both success and error responses with pagination support.
 * 
 * @param <T> The type of data being returned
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * Response timestamp in ISO 8601 format
     */
    private LocalDateTime timestamp;

    /**
     * HTTP status code
     */
    private int status;

    /**
     * Response message (success or error message)
     */
    private String message;

    /**
     * Success flag - true for successful responses, false for errors
     */
    private boolean success;

    /**
     * The actual data being returned
     */
    private T data;

    /**
     * Pagination information (if applicable)
     */
    private PaginationInfo pagination;

    /**
     * Cursor-based pagination info (API-08)
     */
    private CursorPaginationInfo cursorPagination;

    /**
     * Error details (only populated for error responses)
     */
    private ErrorDetails error;

    /**
     * Create a successful response without data
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .message(message)
                .success(true)
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .message("Success")
                .success(true)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .message(message)
                .success(true)
                .data(data)
                .build();
    }

    /**
     * Create a successful response with data and pagination
     */
    public static <T> ApiResponse<T> success(String message, T data, PaginationInfo pagination) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .message(message)
                .success(true)
                .data(data)
                .pagination(pagination)
                .build();
    }

    /**
     * Create a successful response with data and cursor pagination (API-08)
     */
    public static <T> ApiResponse<T> success(String message, T data, CursorPaginationInfo cursorPagination) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(200)
                .message(message)
                .success(true)
                .data(data)
                .cursorPagination(cursorPagination)
                .build();
    }

    /**
     * Create an error response
     */
    public static <T> ApiResponse<T> error(int status, String message) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .success(false)
                .build();
    }

    /**
     * Create an error response with error details
     */
    public static <T> ApiResponse<T> error(int status, String message, ErrorDetails error) {
        return ApiResponse.<T>builder()
                .timestamp(LocalDateTime.now())
                .status(status)
                .message(message)
                .success(false)
                .error(error)
                .build();
    }

    /**
     * Pagination information for paginated responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationInfo {
        private int currentPage;
        private int pageSize;
        private long totalElements;
        private int totalPages;
        private boolean hasNext;
        private boolean hasPrevious;
    }

    /**
     * Cursor-based pagination info for stable pagination
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CursorPaginationInfo {
        private String nextCursor;
        private Boolean hasMore;
        private Integer count;
        private Integer pageSize;
    }

    /**
     * Error details for error responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetails {
        private String code;
        private String details;
        private String field;
    }
}
