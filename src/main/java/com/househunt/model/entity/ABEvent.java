package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * A/B Test Event Tracking Entity
 * 
 * Stores user events and conversions for A/B test analysis.
 */
@Entity
@Table(name = "ab_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ABEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * User ID who triggered the event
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
     * Event name (e.g., "button_clicked", "purchase_completed")
     */
    @Column(nullable = false)
    private String eventName;

    /**
     * Optional event metadata (JSON string)
     */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    /**
     * When the event occurred
     */
    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}