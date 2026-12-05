package com.househunt.exception;

/**
 * Exception thrown when a user exceeds appointment creation rate limits
 */
public class RateLimitExceededException extends RuntimeException {

    private Long userId;
    private int currentCount;
    private int maxAllowed;
    private String resetTime;

    public RateLimitExceededException(String message) {
        super(message);
    }

    public RateLimitExceededException(String message, Long userId, int currentCount, int maxAllowed, String resetTime) {
        super(message);
        this.userId = userId;
        this.currentCount = currentCount;
        this.maxAllowed = maxAllowed;
        this.resetTime = resetTime;
    }

    public Long getUserId() {
        return userId;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }

    public String getResetTime() {
        return resetTime;
    }
}