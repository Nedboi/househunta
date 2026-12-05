package com.househunt.event;

import com.househunt.model.enums.SwipeDirection;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when a swipe action is recorded
 * Enables decoupled event-driven architecture
 */
@Getter
public class SwipeRecordedEvent extends ApplicationEvent {

    private final Long landlordId;
    private final Long tenantId;
    private final Long propertyId;
    private final Long swipeActionId;
    private final SwipeDirection direction;

    public SwipeRecordedEvent(Object source, Long landlordId, Long tenantId,
            Long propertyId, Long swipeActionId, SwipeDirection direction) {
        super(source);
        this.landlordId = landlordId;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
        this.swipeActionId = swipeActionId;
        this.direction = direction;
    }
}