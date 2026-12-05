package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Per-property tenant matching configuration owned by the landlord/agent.
 *
 * <p>Each objective criterion has three controls:</p>
 * <ul>
 *   <li><code>*Enabled</code> - whether the criterion is evaluated at all.</li>
 *   <li><code>*Mandatory</code> - whether failing it blocks a match.</li>
 *   <li><code>*Value</code> - the acceptable value / threshold.</li>
 * </ul>
 *
 * <p>Profile attributes (gender, ethnicity, religion, marital status) are
 * collected and displayed for transparency only. They are deliberately NOT
 * wired into the eligibility engine and must never drive automated housing
 * decisions.</p>
 *
 * <p>One row per property; a landlord's configuration for Property A never
 * affects Property B.</p>
 */
@Entity
@Table(name = "property_matching_criteria", uniqueConstraints = {
        @UniqueConstraint(name = "uk_pmc_property", columnNames = { "property_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyMatchingCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false, unique = true)
    private Property property;

    // ---- 1. Age ----
    @Column(name = "age_enabled")
    @Builder.Default
    private Boolean ageEnabled = false;
    @Column(name = "age_mandatory")
    @Builder.Default
    private Boolean ageMandatory = false;
    @Column(name = "age_min")
    private Integer ageMin;
    @Column(name = "age_max")
    private Integer ageMax;

    // ---- 2. Occupation / employment ----
    @Column(name = "occupation_enabled")
    @Builder.Default
    private Boolean occupationEnabled = false;
    @Column(name = "occupation_mandatory")
    @Builder.Default
    private Boolean occupationMandatory = false;
    /** Comma-separated list of acceptable EmploymentType names (empty = any). */
    @Column(name = "occupation_value", length = 500)
    private String occupationValue;

    // ---- 3. Monthly income ----
    @Column(name = "income_enabled")
    @Builder.Default
    private Boolean incomeEnabled = false;
    @Column(name = "income_mandatory")
    @Builder.Default
    private Boolean incomeMandatory = false;
    @Column(name = "min_monthly_income", precision = 14, scale = 2)
    private BigDecimal minMonthlyIncome;

    // ---- 4. Employment / income verification ----
    @Column(name = "employment_verification_enabled")
    @Builder.Default
    private Boolean employmentVerificationEnabled = false;
    @Column(name = "employment_verification_mandatory")
    @Builder.Default
    private Boolean employmentVerificationMandatory = false;

    // ---- 5. Number of occupants ----
    @Column(name = "occupants_enabled")
    @Builder.Default
    private Boolean occupantsEnabled = false;
    @Column(name = "occupants_mandatory")
    @Builder.Default
    private Boolean occupantsMandatory = false;
    @Column(name = "max_occupants")
    private Integer maxOccupants;

    // ---- 6. Move-in date ----
    @Column(name = "move_in_date_enabled")
    @Builder.Default
    private Boolean moveInDateEnabled = false;
    @Column(name = "move_in_date_mandatory")
    @Builder.Default
    private Boolean moveInDateMandatory = false;
    /** Property must be available on or before this date. */
    @Column(name = "available_from")
    private LocalDate availableFrom;

    // ---- 7. Lease duration ----
    @Column(name = "lease_duration_enabled")
    @Builder.Default
    private Boolean leaseDurationEnabled = false;
    @Column(name = "lease_duration_mandatory")
    @Builder.Default
    private Boolean leaseDurationMandatory = false;
    @Column(name = "min_lease_months")
    private Integer minLeaseMonths;

    // ---- 8. Rental references ----
    @Column(name = "rental_references_enabled")
    @Builder.Default
    private Boolean rentalReferencesEnabled = false;
    @Column(name = "rental_references_mandatory")
    @Builder.Default
    private Boolean rentalReferencesMandatory = false;
    @Column(name = "min_rental_references")
    @Builder.Default
    private Integer minRentalReferences = 0;

    // ---- 9. Guarantor ----
    @Column(name = "guarantor_enabled")
    @Builder.Default
    private Boolean guarantorEnabled = false;
    @Column(name = "guarantor_mandatory")
    @Builder.Default
    private Boolean guarantorMandatory = false;

    // ---- 10. Pets ----
    @Column(name = "pets_enabled")
    @Builder.Default
    private Boolean petsEnabled = false;
    @Column(name = "pets_mandatory")
    @Builder.Default
    private Boolean petsMandatory = false;
    @Column(name = "pets_allowed")
    @Builder.Default
    private Boolean petsAllowed = false;

    // ---- 11. Smoking ----
    @Column(name = "smoking_enabled")
    @Builder.Default
    private Boolean smokingEnabled = false;
    @Column(name = "smoking_mandatory")
    @Builder.Default
    private Boolean smokingMandatory = false;
    @Column(name = "smoking_allowed")
    @Builder.Default
    private Boolean smokingAllowed = false;

    // ---- 12. Other property-specific requirements ----
    @Column(name = "other_enabled")
    @Builder.Default
    private Boolean otherEnabled = false;
    @Column(name = "other_mandatory")
    @Builder.Default
    private Boolean otherMandatory = false;
    @Column(name = "other_value", length = 1000)
    private String otherValue;

    // ---- Display-only profile attributes (never affect eligibility) ----
    @Column(name = "gender_enabled")
    @Builder.Default
    private Boolean genderEnabled = false;
    @Column(name = "gender_value", length = 100)
    private String genderValue;

    @Column(name = "ethnicity_enabled")
    @Builder.Default
    private Boolean ethnicityEnabled = false;
    @Column(name = "ethnicity_value", length = 100)
    private String ethnicityValue;

    @Column(name = "religion_enabled")
    @Builder.Default
    private Boolean religionEnabled = false;
    @Column(name = "religion_value", length = 100)
    private String religionValue;

    @Column(name = "marital_status_enabled")
    @Builder.Default
    private Boolean maritalStatusEnabled = false;
    @Column(name = "marital_status_value", length = 100)
    private String maritalStatusValue;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}