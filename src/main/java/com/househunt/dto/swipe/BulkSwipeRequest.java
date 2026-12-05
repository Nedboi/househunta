package com.househunt.dto.swipe;

import com.househunt.model.enums.SwipeDirection;
import lombok.Data;

import java.util.List;

/**
 * Request DTO for bulk swipe operations
 */
@Data
public class BulkSwipeRequest {
    private List<Long> propertyIds;
    private SwipeDirection direction;
    private String reason;
}