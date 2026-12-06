package com.househunt.model.entity;

import com.househunt.model.enums.AcquisitionCity;
import com.househunt.model.enums.ProspectReviewStatus;
import com.househunt.model.enums.RentalIntent;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A prospective tenant identified from rental-intent content. Only publicly
 * available / authorised fields are stored; no private contact details.
 */
@Entity
@Table(name = "tenant_prospects", indexes = {
        @Index(name = "idx_prospect_city", columnList = "city"),
        @Index(name = "idx_prospect_neighbourhood", columnList = "neighbourhood"),
        @Index(name = "idx_prospect_intent", columnList = "intent_category"),
        @Index(name = "idx_prospect_review", columnList = "review_status")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_prospect_platform_comment", columnNames = { "source_platform", "source_comment_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantProspect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_username", length = 150)
    private String publicUsername;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @Column(name = "source_platform", length = 50)
    private String sourcePlatform;

    @Column(name = "source_video_url", length = 500)
    private String sourceVideoUrl;

    @Column(name = "source_comment_id", length = 120)
    private String sourceCommentId;

    @Column(name = "comment_text", columnDefinition = "TEXT")
    private String commentText;

    @Column(name = "discovery_date")
    private LocalDate discoveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "city", length = 30)
    private AcquisitionCity city;

    @Column(name = "neighbourhood", length = 150)
    private String neighbourhood;

    @Column(name = "property_type", length = 80)
    private String propertyType;

    @Column(name = "bedrooms")
    private Integer bedrooms;

    @Column(name = "budget", precision = 14, scale = 2)
    private BigDecimal budget;

    @Column(name = "rental_timeframe", length = 60)
    private String rentalTimeframe;

    @Column(name = "urgency", length = 40)
    private String urgency;

    @Enumerated(EnumType.STRING)
    @Column(name = "intent_category", length = 20)
    private RentalIntent intentCategory;

    @Column(name = "confidence")
    private Integer confidence;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", length = 20)
    @Builder.Default
    private ProspectReviewStatus reviewStatus = ProspectReviewStatus.PENDING;

    @Column(name = "lead_score")
    private Integer leadScore;

    @Column(name = "campaign_id")
    private Long campaignId;

    @Column(name = "outreach_permission")
    @Builder.Default
    private Boolean outreachPermission = false;

    @Column(name = "data_retention_expiry")
    private LocalDate dataRetentionExpiry;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}