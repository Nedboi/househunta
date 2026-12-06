package com.househunt.model.enums;

/**
 * Delivery lifecycle of a WhatsApp notification.
 */
public enum WhatsAppDeliveryStatus {
    PENDING,
    QUEUED,
    SENT,
    DELIVERED,
    READ,
    FAILED,
    SUPPRESSED
}