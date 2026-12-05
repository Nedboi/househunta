package com.househunt.model.enums;

/**
 * Status of a renter's like against a specific property.
 */
public enum PropertyLikeStatus {
    /** Renter liked the property and it is awaiting evaluation. */
    LIKED,
    /** Renter liked and all mandatory criteria passed (match created). */
    MATCHED,
    /** Renter liked but did not satisfy mandatory criteria. */
    INELIGIBLE,
    /** Renter liked and the match is pending owner review. */
    PENDING
}