package com.househunt.dto.matching;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Transport object for a property's tenant matching configuration.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchingCriteriaDto {

    private Long id;
    private Long propertyId;

    private Boolean ageEnabled;
    private Boolean ageMandatory;
    private Integer ageMin;
    private Integer ageMax;

    private Boolean occupationEnabled;
    private Boolean occupationMandatory;
    private String occupationValue;

    private Boolean incomeEnabled;
    private Boolean incomeMandatory;
    private BigDecimal minMonthlyIncome;

    private Boolean employmentVerificationEnabled;
    private Boolean employmentVerificationMandatory;

    private Boolean occupantsEnabled;
    private Boolean occupantsMandatory;
    private Integer maxOccupants;

    private Boolean moveInDateEnabled;
    private Boolean moveInDateMandatory;
    private LocalDate availableFrom;

    private Boolean leaseDurationEnabled;
    private Boolean leaseDurationMandatory;
    private Integer minLeaseMonths;

    private Boolean rentalReferencesEnabled;
    private Boolean rentalReferencesMandatory;
    private Integer minRentalReferences;

    private Boolean guarantorEnabled;
    private Boolean guarantorMandatory;

    private Boolean petsEnabled;
    private Boolean petsMandatory;
    private Boolean petsAllowed;

    private Boolean smokingEnabled;
    private Boolean smokingMandatory;
    private Boolean smokingAllowed;

    private Boolean otherEnabled;
    private Boolean otherMandatory;
    private String otherValue;

    // Display-only profile attributes (never affect eligibility)
    private Boolean genderEnabled;
    private String genderValue;
    private Boolean ethnicityEnabled;
    private String ethnicityValue;
    private Boolean religionEnabled;
    private String religionValue;
    private Boolean maritalStatusEnabled;
    private String maritalStatusValue;
}