package com.househunt.model.entity;

import com.househunt.model.enums.*;
import com.househunt.security.XssSafe;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tenant_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // Social profiles are accessed via User entity, not directly from TenantProfile
    // Use socialProfileRepository.findByUserId(user.getId()) to fetch social
    // profiles

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name must not exceed 100 characters")
    @XssSafe
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name must not exceed 100 characters")
    @XssSafe
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    @XssSafe
    @Column
    private String phone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Transient
    public Integer getAge() {
        if (dateOfBirth == null)
            return null;
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "marital_status", nullable = false)
    @Builder.Default
    private MaritalStatus maritalStatus = MaritalStatus.SINGLE;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false)
    private EmploymentType employmentType;

    // HIGH-3 FIX: @XssSafe on all user input fields
    @Size(max = 200, message = "Employer name must not exceed 200 characters")
    @XssSafe
    @Column(name = "employer_name")
    private String employerName;

    @Size(max = 200, message = "Job title must not exceed 200 characters")
    @XssSafe
    @Column(name = "job_title")
    private String jobTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "income_range", nullable = false)
    private IncomeRange incomeRange;

    @Column(name = "income_verified")
    @Builder.Default
    private Boolean incomeVerified = false;

    // Budget fields for tenant affordability matching (BL-01 FIX)
    @Column(name = "min_budget")
    private Integer minBudget;

    @Column(name = "max_budget")
    private Integer maxBudget;

    @Column(name = "move_in_date")
    private LocalDate moveInDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "education_level", nullable = false)
    private EducationLevel educationLevel;

    @Column(name = "rental_history_years")
    @Builder.Default
    private Integer rentalHistoryYears = 0;

    // HIGH-3 FIX: @XssSafe on user input field
    @Size(max = 500, message = "Previous landlord contact must not exceed 500 characters")
    @XssSafe
    @Column(name = "previous_landlord_contact")
    private String previousLandlordContact;

    @Column(name = "has_eviction_history")
    @Builder.Default
    private Boolean hasEvictionHistory = false;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Column(name = "verification_date")
    private LocalDateTime verificationDate;

    @Column(name = "kyc_document_url")
    private String kycDocumentUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false)
    @Builder.Default
    private KycStatus kycStatus = KycStatus.PENDING;

    @Column(name = "profile_completeness_score")
    @Builder.Default
    private Integer profileCompletenessScore = 0;

    @Column(name = "notify_on_new_property")
    @Builder.Default
    private Boolean notifyOnNewProperty = true;

    // HIGH-3 FIX: @XssSafe on user input field
    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    @XssSafe(allowBasicFormatting = true)
    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    // ================================================================
    // Swipe-to-match tenancy fields
    // ================================================================

    /** Voluntary self-declared monthly income (used for objective affordability checks). */
    @Column(name = "monthly_income", precision = 14, scale = 2)
    private java.math.BigDecimal monthlyIncome;

    /** Number of people who would occupy the property. */
    @Column(name = "num_occupants")
    private Integer numOccupants;

    /** Free-text employment status (e.g. "Employed", "Self-employed"). */
    @Size(max = 100)
    @XssSafe
    @Column(name = "employment_status", length = 100)
    private String employmentStatus;

    /** Renter's preferred move-in date (may differ from moveInDate). */
    @Column(name = "preferred_move_in_date")
    private LocalDate preferredMoveInDate;

    /** Whether the renter has a guarantor available. */
    @Column(name = "has_guarantor")
    @Builder.Default
    private Boolean hasGuarantor = false;

    /** Whether the renter keeps pets. */
    @Column(name = "has_pets")
    @Builder.Default
    private Boolean hasPets = false;

    /** Whether the renter smokes. */
    @Column(name = "smokes")
    @Builder.Default
    private Boolean smokes = false;

    /** Voluntary profile attributes (display only, never used for eligibility). */
    @Size(max = 100)
    @XssSafe
    @Column(name = "ethnicity", length = 100)
    private String ethnicity;

    @Size(max = 100)
    @XssSafe
    @Column(name = "religion", length = 100)
    private String religion;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Soft delete fields
    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    public enum KycStatus {
        PENDING, APPROVED, REJECTED
    }
}