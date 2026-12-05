package com.househunt.dto.matching;

import com.househunt.model.enums.EmploymentType;
import com.househunt.model.enums.Gender;
import com.househunt.model.enums.MaritalStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Renter tenancy / profile fields used by registration and the profile page.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RenterProfileDto {

    private String firstName;
    private String lastName;
    private String phone;
    private LocalDate dateOfBirth;
    private Integer age;

    private Gender gender;
    private MaritalStatus maritalStatus;

    private EmploymentType employmentType;
    private String employmentStatus;
    private String jobTitle;
    private String employerName;
    private Boolean incomeVerified;

    private BigDecimal monthlyIncome;
    private Integer numOccupants;
    private LocalDate preferredMoveInDate;
    private LocalDate moveInDate;

    private Boolean hasGuarantor;
    private Boolean hasPets;
    private Boolean smokes;

    // Voluntary profile attributes (display only)
    private String ethnicity;
    private String religion;

    private Integer minBudget;
    private Integer maxBudget;
}