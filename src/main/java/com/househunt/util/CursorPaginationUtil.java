package com.househunt.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Base64;

/**
 * Cursor-based pagination utility (API-08)
 * Solves the issue of offset pagination breaking on concurrent inserts
 * Uses created_at timestamp as the cursor for stable pagination
 */
@Component
public class CursorPaginationUtil {

    private final ObjectMapper objectMapper;

    public CursorPaginationUtil() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    /**
     * Encode cursor from page number and timestamp
     * 
     * @param page          Page number (0-indexed)
     * @param lastCreatedAt Timestamp of the last item in the previous page
     * @return Encoded cursor string
     */
    public String encodeCursor(int page, Instant lastCreatedAt) {
        CursorData cursor = new CursorData(page, lastCreatedAt != null ? lastCreatedAt.toEpochMilli() : null);
        try {
            String json = objectMapper.writeValueAsString(cursor);
            return Base64.getEncoder().encodeToString(json.getBytes());
        } catch (JsonProcessingException e) {
            return "";
        }
    }

    /**
     * Decode cursor to get page number and timestamp
     * 
     * @param cursor Encoded cursor string
     * @return CursorData containing page and timestamp
     */
    public CursorData decodeCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return new CursorData(0, null);
        }

        try {
            String json = new String(Base64.getDecoder().decode(cursor));
            return objectMapper.readValue(json, CursorData.class);
        } catch (Exception e) {
            return new CursorData(0, null);
        }
    }

    /**
     * Create a cursor string from the last item's created_at timestamp
     * 
     * @param lastCreatedAt The created_at timestamp of the last item
     * @return Cursor string
     */
    public String createCursor(Instant lastCreatedAt) {
        return encodeCursor(0, lastCreatedAt);
    }

    /**
     * Build next cursor from last item
     * 
     * @param lastCreatedAt Last item's created_at timestamp
     * @param currentPage   Current page number
     * @return Next cursor string
     */
    public String getNextCursor(Instant lastCreatedAt, int currentPage) {
        return encodeCursor(currentPage + 1, lastCreatedAt);
    }

    /**
     * Check if there are more items based on requested size vs returned size
     * 
     * @param requestedSize Requested page size
     * @param returnedSize  Actual returned size
     * @return true if there are more items
     */
    public boolean hasMore(int requestedSize, int returnedSize) {
        return returnedSize >= requestedSize;
    }

    /**
     * Cursor data holder class
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CursorData {
        private int page;
        private Long timestamp; // Epoch milliseconds
    }
}