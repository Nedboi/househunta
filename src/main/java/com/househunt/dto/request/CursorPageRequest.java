package com.househunt.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cursor-based pagination request parameters
 * Used for stable pagination that doesn't break on concurrent inserts
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CursorPageRequest {

    /**
     * Cursor - typically the ID or created_at timestamp of the last item
     */
    private String cursor;

    /**
     * The field to use for cursor (default: createdAt)
     */
    @Builder.Default
    private String cursorField = "createdAt";

    /**
     * Number of items per page (default: 20, max: 100)
     */
    @Builder.Default
    private Integer pageSize = 20;

    /**
     * Sort direction (asc or desc)
     */
    @Builder.Default
    private String sortDir = "desc";

    /**
     * Validate and sanitize input
     */
    public void validate() {
        if (pageSize == null || pageSize < 1) {
            pageSize = 20;
        }
        if (pageSize > 100) {
            pageSize = 100;
        }
        if (cursorField == null || cursorField.isBlank()) {
            cursorField = "createdAt";
        }
        if (sortDir == null || sortDir.isBlank()) {
            sortDir = "desc";
        }
    }
}