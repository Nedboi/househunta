package com.househunt.dto.swipe;

import com.househunt.model.enums.SwipeDirection;
import lombok.Builder;
import lombok.Data;

/**
 * Result DTO for individual bulk swipe operation
 */
@Data
@Builder
public class BulkSwipeResult {
    private Long propertyId;
    private boolean success;
    private String message;
    private SwipeDirection direction;
}