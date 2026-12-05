package com.househunt.service.ai.gateway;

public class AiGatewayException extends RuntimeException {

    private final String provider;
    private final String model;
    private final Boolean retryable;
    private final Integer statusCode;

    public AiGatewayException(String message) {
        super(message);
        this.provider = null;
        this.model = null;
        this.retryable = null;
        this.statusCode = null;
    }

    public AiGatewayException(String message, String provider, String model, Boolean retryable, Integer statusCode) {
        super(message);
        this.provider = provider;
        this.model = model;
        this.retryable = retryable;
        this.statusCode = statusCode;
    }

    public AiGatewayException(String message, Throwable cause) {
        super(message, cause);
        this.provider = null;
        this.model = null;
        this.retryable = null;
        this.statusCode = null;
    }

    public String getProvider() { return provider; }
    public String getModel() { return model; }
    public Boolean getRetryable() { return retryable; }
    public Integer getStatusCode() { return statusCode; }
}
