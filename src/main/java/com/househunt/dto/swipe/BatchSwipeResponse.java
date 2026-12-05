package com.househunt.dto.swipe;

import com.househunt.model.enums.SwipeDirection;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Response DTO for batch swipe operations
 */
@Data
@Builder
public class BatchSwipeResponse {
    private SwipeDirection direction;
    private int requestedCount;
    private int actualCount;
    private List<Long> swipedPropertyIds;
}