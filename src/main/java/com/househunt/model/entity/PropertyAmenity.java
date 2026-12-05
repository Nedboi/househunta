package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "property_amenities", uniqueConstraints = {
        @UniqueConstraint(name = "uk_property_amenity", columnNames = { "property_id", "amenity_key" })
}, indexes = {
        @Index(name = "idx_property_amenities_property", columnList = "property_id"),
        @Index(name = "idx_property_amenities_key", columnList = "amenity_key")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyAmenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false, foreignKey = @ForeignKey(name = "fk_amenity_property"))
    private Property property;

    @Column(name = "amenity_key", nullable = false, length = 100)
    private String amenityKey;

    @Column(name = "amenity_value", length = 255)
    private String amenityValue;

    @Builder.Default
    @Column(name = "is_highlighted")
    private Boolean isHighlighted = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}