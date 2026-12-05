package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "property_locations", uniqueConstraints = @UniqueConstraint(columnNames = { "property_id",
        "location_id" }), indexes = {
                @Index(name = "idx_property_location_property", columnList = "property_id"),
                @Index(name = "idx_property_location_location", columnList = "location_id")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}