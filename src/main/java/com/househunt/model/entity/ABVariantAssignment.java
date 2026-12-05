package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A/B Test Variant Assignment Entity
 * 
 * Stores which variant each user has been assigned to in each experiment.
 */
@Entity
@Table(name = "ab_variant_assignments", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id",
        "experiment_id" }))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ABVariantAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User ID who was assigned to this variant
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * Experiment identifier
     */
    @Column(nullable = false)
    private String experimentId;

    /**
     * Assigned variant (e.g., "control", "variant_a")
     */
    @Column(nullable = false)
    private String variant;

    /**
     * When the assignment was made
     */
    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime assignedAt = LocalDateTime.now();
}