package com.househunt.dto.acquisition;

import com.househunt.model.enums.HousingListingCategory;
import lombok.*;

import java.math.BigDecimal;

/** Result of AI/rule-based classification of a property advertisement or comment. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingClassificationResult {
    private HousingListingCategory category;
    private Integer confidence;
    private String reason;
    private String propertyType;
    private Integer bedrooms;
    private BigDecimal budget;
    private String neighbourhood;
    private String urgency;
    private String timeframe;
}