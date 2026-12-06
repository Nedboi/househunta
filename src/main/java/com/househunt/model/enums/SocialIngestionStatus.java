package com.househunt.model.enums;

/** Lifecycle of a social URL ingestion job. */
public enum SocialIngestionStatus {
    PENDING,
    QUEUED,
    PROCESSING,
    COMPLETED,
    PARTIALLY_COMPLETED,
    FAILED,
    REQUIRES_AUTHORISATION,
    UNSUPPORTED_SOURCE
}