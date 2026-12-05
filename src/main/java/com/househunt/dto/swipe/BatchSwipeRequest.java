package com.househunt.dto.swipe;

import com.househunt.model.enums.SwipeDirection;
import lombok.Data;

/**
 * Request DTO for batch swipe operations - swipe on next N properties in queue
 */
@Data
public class BatchSwipeRequest {
    private SwipeDirection direction;
    private int count;
}