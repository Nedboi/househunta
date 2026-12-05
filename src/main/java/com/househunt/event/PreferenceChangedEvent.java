package com.househunt.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when landlord preferences change
 * Used to notify affected tenants and invalidate caches
 */
@Getter
public class PreferenceChangedEvent extends ApplicationEvent {

    private final Long landlordId;
    private final Long propertyId;
    private final String changeType; // "CREATED", "UPDATED", "DELETED"

    public PreferenceChangedEvent(Object source, Long landlordId, Long propertyId, String changeType) {
        super(source);
        this.landlordId = landlordId;
        this.propertyId = propertyId;
        this.changeType = changeType;
    }
}