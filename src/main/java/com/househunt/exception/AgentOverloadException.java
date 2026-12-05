package com.househunt.exception;

/**
 * Exception thrown when an agent has reached their maximum appointment capacity
 */
public class AgentOverloadException extends RuntimeException {

    private Long agentId;
    private int currentCount;
    private int maxAllowed;

    public AgentOverloadException(String message) {
        super(message);
    }

    public AgentOverloadException(String message, Long agentId, int currentCount, int maxAllowed) {
        super(message);
        this.agentId = agentId;
        this.currentCount = currentCount;
        this.maxAllowed = maxAllowed;
    }

    public Long getAgentId() {
        return agentId;
    }

    public int getCurrentCount() {
        return currentCount;
    }

    public int getMaxAllowed() {
        return maxAllowed;
    }

    public int getRemaining() {
        return Math.max(0, maxAllowed - currentCount);
    }
}