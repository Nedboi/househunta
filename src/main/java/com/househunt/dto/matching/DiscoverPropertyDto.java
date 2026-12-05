package com.househunt.dto.matching;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * A property card in the renter discovery feed, enriched with the renter's
 * like/match status.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoverPropertyDto {

    private Long propertyId;
    private String title;
    private String description;
    private String propertyType;
    private String addressLine1;
    private String neighbourhood;
    private String city;
    private String state;
    private BigDecimal rentAmount;
    private Integer bedrooms;
    private BigDecimal bathrooms;
    private Boolean hasFurnished;
    private Boolean hasParking;
    private Boolean petFriendly;
    private List<String> amenities;
    private List<String> images;
    private String primaryImageUrl;
    private Integer photoCount;
    private LocalDate availableFrom;

    private Long landlordId;
    private String landlordName;
    private Boolean landlordVerified;

    private String likeStatus;
    private String matchStatus;
}