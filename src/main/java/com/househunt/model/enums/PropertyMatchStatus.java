package com.househunt.model.enums;

/**
 * Lifecycle status of a renter <-> property match produced by the
 * swipe-to-match engine.
 */
public enum PropertyMatchStatus {
    LIKED,
    PENDING_REVIEW,
    MATCHED,
    NOT_QUALIFIED,
    REJECTED,
    EXPIRED
}