package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "property_reviews", uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_tenant_review", columnNames = { "property_id", "tenant_id" })
}, indexes = {
        @Index(name = "idx_property_reviews_property", columnList = "property_id, rating"),
        @Index(name = "idx_property_reviews_tenant", columnList = "tenant_id"),
        @Index(name = "idx_property_reviews_rating", columnList = "rating"),
        @Index(name = "idx_property_reviews_created", columnList = "created_at"),
        @Index(name = "idx_property_reviews_listing", columnList = "property_id, is_deleted, rating, created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE property_reviews SET is_deleted = TRUE, deleted_at = NOW() WHERE id = ?")
@SQLRestriction("is_deleted = FALSE")
public class PropertyReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_property"))
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false, foreignKey = @ForeignKey(name = "fk_review_tenant"))
    private User tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", foreignKey = @ForeignKey(name = "fk_review_match"))
    private SwipeMatch match;

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "review_title", length = 200)
    private String reviewTitle;

    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText;

    @Column(name = "landlord_response", columnDefinition = "TEXT")
    private String landlordResponse;

    @Column(name = "landlord_responded_at")
    private LocalDateTime landlordRespondedAt;

    @Column(name = "is_anonymous")
    @Builder.Default
    private Boolean isAnonymous = false;

    @Column(name = "is_verified")
    @Builder.Default
    private Boolean isVerified = false;

    @Builder.Default
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void addLandlordResponse(String response) {
        this.landlordResponse = response;
        this.landlordRespondedAt = LocalDateTime.now();
    }
}