package com.househunt.model.entity;

import com.househunt.model.enums.PropertyLikeStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A renter's like (right swipe) against a property.
 *
 * <p>Exactly one row per (property, tenant) pair is kept; repeated likes update
 * the existing row rather than creating duplicates.</p>
 */
@Entity
@Table(name = "property_likes", uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_likes_property_tenant", columnNames = { "property_id", "tenant_id" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private PropertyLikeStatus status = PropertyLikeStatus.LIKED;

    /** Whether the renter satisfied all enabled mandatory criteria. */
    @Column(name = "eligible")
    private Boolean eligible;

    @Column(name = "evaluation_note", length = 1000)
    private String evaluationNote;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}