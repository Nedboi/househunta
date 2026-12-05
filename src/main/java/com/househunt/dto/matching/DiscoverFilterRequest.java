package com.househunt.dto.matching;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Discovery filter parameters (all optional).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiscoverFilterRequest {

    private String state;
    private String city;
    private String neighbourhood;
    private String area;

    private BigDecimal minRent;
    private BigDecimal maxRent;

    private Integer bedrooms;
    private Integer bathrooms;
    private String propertyType;
    private Boolean furnished;
    private Boolean parking;
    private List<String> amenities;

    private Integer page;
    private Integer size;
}