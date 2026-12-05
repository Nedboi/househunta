package com.househunt.exception;

/**
 * Exception thrown when a user attempts to swipe but has reached their free
 * swipe limit
 * and does not have an active subscription.
 */
public class SwipeLimitExceededException extends RuntimeException {

    private final int remainingSwipes;
    private final int freeSwipesUsed;

    public SwipeLimitExceededException(String message, int remainingSwipes, int freeSwipesUsed) {
        super(message);
        this.remainingSwipes = remainingSwipes;
        this.freeSwipesUsed = freeSwipesUsed;
    }

    public SwipeLimitExceededException(String message) {
        super(message);
        this.remainingSwipes = 0;
        this.freeSwipesUsed = 0;
    }

    public int getRemainingSwipes() {
        return remainingSwipes;
    }

    public int getFreeSwipesUsed() {
        return freeSwipesUsed;
    }
}