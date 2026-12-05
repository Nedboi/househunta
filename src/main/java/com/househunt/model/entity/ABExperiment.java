package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A/B Test Experiment Entity
 * 
 * Stores experiment configuration and user variant assignments.
 */
@Entity
@Table(name = "ab_experiments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ABExperiment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique experiment identifier (e.g., "onboarding_flow_v2")
     */
    @Column(nullable = false, unique = true)
    private String experimentId;

    /**
     * Human-readable experiment name
     */
    @Column(nullable = false)
    private String name;

    /**
     * Experiment description
     */
    @Column(length = 1000)
    private String description;

    /**
     * Start date of the experiment
     */
    @Column(nullable = false)
    private LocalDateTime startDate;

    /**
     * End date of the experiment (null = no end date)
     */
    private LocalDateTime endDate;

    /**
     * Traffic percentage (0-100) - how many users are included
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer trafficPercentage = 100;

    /**
     * Whether the experiment is active
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * JSON string of variant configurations
     * Example: {"control": 50, "variant_a": 25, "variant_b": 25}
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String variants;

    /**
     * Target user roles (comma-separated: TENANT,LANDLORD)
     * Empty = all roles
     */
    private String targetRoles;

    /**
     * When the experiment was created
     */
    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * When the experiment was last updated
     */
    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}