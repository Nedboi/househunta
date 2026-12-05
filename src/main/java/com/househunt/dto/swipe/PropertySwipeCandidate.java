package com.househunt.dto.swipe;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for property candidates in tenant swipe queue
 * Represents a property that a tenant can swipe on
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertySwipeCandidate {

    private Long propertyId;
    private String title;
    private String description;
    private String address;
    private String city;
    private String state;
    private BigDecimal rentAmount;
    private Integer bedrooms;
    private BigDecimal bathrooms;
    private String propertyType;
    private Boolean isAvailable;
    private String listingStatus;
    private String primaryImageUrl;
    private LocalDateTime createdAt;
    private LocalDate availableFrom;

    // Landlord info (limited for privacy before match)
    private Long landlordId;
    private String landlordFirstName;
}