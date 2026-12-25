package com.househunt.dto.viewing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Filter parameters for the admin viewing session listing.
 * All fields are optional.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ViewingSessionFilter {

    private String status;

    private String lga;

    private Long agentId;

    private Long propertyId;

    private LocalDate dateFrom;

    private LocalDate dateTo;

    private String capacityStatus;
}
