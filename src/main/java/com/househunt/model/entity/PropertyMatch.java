package com.househunt.model.entity;

import com.househunt.model.enums.PropertyMatchStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A match between a renter and a property, created only when the renter
 * satisfies every enabled mandatory matching criterion configured by the
 * property owner.
 */
@Entity
@Table(name = "property_matches", uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_matches_property_tenant", columnNames = { "property_id", "tenant_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "landlord_id", nullable = false)
    private User landlord;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private PropertyMatchStatus status = PropertyMatchStatus.MATCHED;

    /** Optional 0-100 quality score for ranking. */
    @Column(name = "score")
    private Integer score;

    /** JSON snapshot of the evaluation that produced this match. */
    @Column(name = "evaluation_json", columnDefinition = "JSON")
    private String evaluationJson;

    @Column(name = "matched_at")
    private LocalDateTime matchedAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "declined_at")
    private LocalDateTime declinedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}