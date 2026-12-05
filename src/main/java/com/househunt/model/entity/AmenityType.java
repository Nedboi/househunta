package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "amenity_types", indexes = {
        @Index(name = "idx_amenity_types_category", columnList = "category"),
        @Index(name = "idx_amenity_types_active", columnList = "is_active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmenityType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "amenity_key", nullable = false, unique = true, length = 100)
    private String amenityKey;

    @Column(name = "amenity_name", nullable = false, length = 200)
    private String amenityName;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(length = 100)
    private String icon;

    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;

    @Builder.Default
    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}