package com.househunt.dto.acquisition;

import com.househunt.model.enums.AcquisitionCity;
import com.househunt.model.enums.RentalIntent;
import lombok.*;

import java.math.BigDecimal;

/** Result of rental-intent classification for a comment. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalIntentResult {
    private RentalIntent intent;
    private Integer confidence;
    private String reason;
    private AcquisitionCity city;
    private String neighbourhood;
    private String propertyType;
    private Integer bedrooms;
    private BigDecimal budget;
    private String urgency;
    private String timeframe;
}