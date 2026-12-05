package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "landlord_preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LandlordPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "landlord_id", nullable = false)
    private User landlord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;

    @Column(name = "preferred_marital_status", columnDefinition = "JSON", nullable = false)
    private String preferredMaritalStatus; // JSON array: ["SINGLE", "MARRIED", "FAMILY"]

    @Column(name = "preferred_employment_type", columnDefinition = "JSON", nullable = false)
    private String preferredEmploymentType; // JSON array: ["EMPLOYED", "SELF_EMPLOYED"]

    @Column(name = "preferred_education_level", columnDefinition = "JSON", nullable = false)
    private String preferredEducationLevel; // JSON array: ["BACHELORS", "MASTERS"]

    @Column(name = "min_income")
    private String minIncome; // IncomeRange enum string

    // FIX BL-02: Add rent range filter for tenants
    @Column(name = "rent_min")
    private Integer rentMin; // Minimum rent tenant can afford

    @Column(name = "rent_max")
    private Integer rentMax; // Maximum rent tenant can afford

    // FIX BL-03: Add scoring weights for flexible matching
    @Column(name = "match_weight_age")
    @Builder.Default
    private Integer matchWeightAge = 20;

    @Column(name = "match_weight_income")
    @Builder.Default
    private Integer matchWeightIncome = 25;

    @Column(name = "match_weight_employment")
    @Builder.Default
    private Integer matchWeightEmployment = 15;

    @Column(name = "match_weight_education")
    @Builder.Default
    private Integer matchWeightEducation = 15;

    @Column(name = "match_weight_verified")
    @Builder.Default
    private Integer matchWeightVerified = 25;

    @Column(name = "min_match_score")
    @Builder.Default
    private Integer minMatchScore = 50; // Minimum score out of 100 for a match

    @Column(name = "age_min")
    @Builder.Default
    private Integer ageMin = 18;

    @Column(name = "age_max")
    @Builder.Default
    private Integer ageMax = 99;

    @Column(name = "require_verified")
    @Builder.Default
    private Boolean requireVerified = false;

    @Column(name = "require_social_profiles")
    @Builder.Default
    private Boolean requireSocialProfiles = false;

    @Column(name = "prefer_no_pets")
    @Builder.Default
    private Boolean preferNoPets = false;

    @Column(name = "prefer_no_smoking")
    @Builder.Default
    private Boolean preferNoSmoking = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
