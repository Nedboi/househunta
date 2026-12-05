package com.househunt.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Cursor-based pagination response
 * Provides stable pagination that works with concurrent inserts
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CursorPageResponse<T> {

    /**
     * List of items for current page
     */
    private List<T> data;

    /**
     * Cursor for next page (null if no more pages)
     */
    private String nextCursor;

    /**
     * Whether there are more items after this page
     */
    private Boolean hasMore;

    /**
     * Number of items returned in this page
     */
    private Integer count;

    /**
     * Page size used
     */
    private Integer pageSize;

    /**
     * Create empty response
     */
    public static <T> CursorPageResponse<T> empty() {
        return CursorPageResponse.<T>builder()
                .data(List.of())
                .nextCursor(null)
                .hasMore(false)
                .count(0)
                .pageSize(0)
                .build();
    }
}