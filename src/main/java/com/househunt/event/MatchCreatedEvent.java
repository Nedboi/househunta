package com.househunt.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Event published when a match is created
 * Enables decoupled event-driven architecture for post-match actions
 */
@Getter
public class MatchCreatedEvent extends ApplicationEvent {

    private final String eventId;
    private final Long matchId;
    private final Long landlordId;
    private final Long tenantId;
    private final Long propertyId;
    private final Long applicationId;
    private final String landlordName;
    private final String tenantName;

    public MatchCreatedEvent(Object source, String eventId, Long matchId, Long landlordId,
            Long tenantId, Long propertyId, Long applicationId, String landlordName, String tenantName) {
        super(source);
        this.eventId = eventId;
        this.matchId = matchId;
        this.landlordId = landlordId;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
        this.applicationId = applicationId;
        this.landlordName = landlordName;
        this.tenantName = tenantName;
    }

    /**
     * Static builder method for creating MatchCreatedEvent
     */
    public static MatchCreatedEventBuilder builder() {
        return new MatchCreatedEventBuilder();
    }

    /**
     * Custom builder class that handles the ApplicationEvent source parameter
     */
    public static class MatchCreatedEventBuilder {
        private Object source = new Object(); // Default source
        private String eventId;
        private Long matchId;
        private Long landlordId;
        private Long tenantId;
        private Long propertyId;
        private Long applicationId;
        private String landlordName;
        private String tenantName;

        public MatchCreatedEventBuilder source(Object source) {
            this.source = source;
            return this;
        }

        public MatchCreatedEventBuilder eventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public MatchCreatedEventBuilder matchId(Long matchId) {
            this.matchId = matchId;
            return this;
        }

        public MatchCreatedEventBuilder landlordId(Long landlordId) {
            this.landlordId = landlordId;
            return this;
        }

        public MatchCreatedEventBuilder tenantId(Long tenantId) {
            this.tenantId = tenantId;
            return this;
        }

        public MatchCreatedEventBuilder propertyId(Long propertyId) {
            this.propertyId = propertyId;
            return this;
        }

        public MatchCreatedEventBuilder applicationId(Long applicationId) {
            this.applicationId = applicationId;
            return this;
        }

        public MatchCreatedEventBuilder landlordName(String landlordName) {
            this.landlordName = landlordName;
            return this;
        }

        public MatchCreatedEventBuilder tenantName(String tenantName) {
            this.tenantName = tenantName;
            return this;
        }

        public MatchCreatedEvent build() {
            return new MatchCreatedEvent(source, eventId, matchId, landlordId, tenantId,
                    propertyId, applicationId, landlordName, tenantName);
        }
    }
}