package com.househunt.dto.hh;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExtractionResult {
    private BigDecimal overallConfidence;
    private PropertyFields property;
    private LocationFields location;
    private FinancialFields financial;
    private AgentInfo agent;
    private MediaInfo media;
    private String rawText;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PropertyFields {
        private String title;
        private String propertyType;
        private String transactionType;
        private Integer bedrooms;
        private BigDecimal bathrooms;
        private Integer toilets;
        private Integer livingRooms;
        private Integer floors;
        private String furnishingStatus;
        private Boolean parking;
        private String propertyCondition;
        private String[] facilities;
        private String[] securityFeatures;
        private Map<String, BigDecimal> fieldConfidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationFields {
        private String state;
        private String city;
        private String localGovernmentArea;
        private String neighbourhood;
        private String estate;
        private String street;
        private String nearbyLandmarks;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private Map<String, BigDecimal> fieldConfidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FinancialFields {
        private BigDecimal price;
        private String currency;
        private String rentalPeriod;
        private BigDecimal agencyFee;
        private BigDecimal legalFee;
        private BigDecimal cautionFee;
        private BigDecimal serviceCharge;
        private String paymentConditions;
        private Boolean negotiable;
        private Map<String, BigDecimal> fieldConfidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AgentInfo {
        private String phone;
        private String name;
        private String company;
        private String sourceGroup;
        private Map<String, BigDecimal> fieldConfidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MediaInfo {
        private List<String> imageUrls;
        private List<String> imageDescriptions;
    }
}
