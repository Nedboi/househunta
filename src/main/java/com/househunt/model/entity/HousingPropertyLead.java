package com.househunt.model.entity;

import com.househunt.model.enums.HousingDuplicateStatus;
import com.househunt.model.enums.HousingListingCategory;
import com.househunt.model.enums.HousingVerificationStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A discovered rental property advertisement. */
@Entity
@Table(name = "housing_property_leads", indexes = {
        @Index(name = "idx_housing_lead_neighbourhood", columnList = "neighbourhood"),
        @Index(name = "idx_housing_lead_lga", columnList = "lga"),
        @Index(name = "idx_housing_lead_category", columnList = "ai_category"),
        @Index(name = "idx_housing_lead_verification", columnList = "verification_status"),
        @Index(name = "idx_housing_lead_discovery", columnList = "discovery_date")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_housing_lead_url", columnNames = { "advertisement_url" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingPropertyLead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "property_title", length = 300)
    private String propertyTitle;

    @Column(name = "property_description", columnDefinition = "TEXT")
    private String propertyDescription;

    @Column(name = "neighbourhood", length = 150)
    private String neighbourhood;

    @Enumerated(EnumType.STRING)
    @Column(name = "city", length = 30)
    private com.househunt.model.enums.AcquisitionCity city;

    @Column(name = "lga", length = 120)
    private String lga;

    @Column(name = "property_type", length = 80)
    private String propertyType;

    @Column(name = "bedrooms")
    private Integer bedrooms;

    @Column(name = "bathrooms")
    private Integer bathrooms;

    @Column(name = "asking_rent", precision = 14, scale = 2)
    private BigDecimal askingRent;

    @Column(name = "payment_frequency", length = 40)
    private String paymentFrequency;

    @Column(name = "agency_fee", precision = 14, scale = 2)
    private BigDecimal agencyFee;

    @Column(name = "caution_fee", precision = 14, scale = 2)
    private BigDecimal cautionFee;

    @Column(name = "other_charges", length = 300)
    private String otherCharges;

    @Column(name = "advertisement_url", length = 500, nullable = false)
    private String advertisementUrl;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Column(name = "discovery_date")
    private LocalDate discoveryDate;

    @Column(name = "source_platform", length = 50)
    private String sourcePlatform;

    @Column(name = "advertiser_id")
    private Long advertiserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "ai_category", length = 30)
    private HousingListingCategory aiCategory;

    @Column(name = "ai_confidence")
    private Integer aiConfidence;

    @Column(name = "ai_reason", columnDefinition = "TEXT")
    private String aiReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "duplicate_status", length = 20)
    @Builder.Default
    private HousingDuplicateStatus duplicateStatus = HousingDuplicateStatus.UNIQUE;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", length = 20)
    @Builder.Default
    private HousingVerificationStatus verificationStatus = HousingVerificationStatus.PENDING;

    @Column(name = "date_verified")
    private Boolean dateVerified;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}