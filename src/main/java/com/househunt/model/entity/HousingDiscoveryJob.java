package com.househunt.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** A discovery job execution (config + history). */
@Entity
@Table(name = "housing_discovery_jobs", indexes = {
        @Index(name = "idx_housing_job_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HousingDiscoveryJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 150)
    private String name;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "PENDING";

    @Column(name = "search_window_days")
    @Builder.Default
    private Integer searchWindowDays = 30;

    @Column(name = "max_results_per_source")
    @Builder.Default
    private Integer maxResultsPerSource = 50;

    @Column(name = "max_queries")
    @Builder.Default
    private Integer maxQueries = 100;

    @Column(name = "processed")
    @Builder.Default
    private Integer processed = 0;

    @Column(name = "created_count")
    @Builder.Default
    private Integer createdCount = 0;

    @Column(name = "failed_count")
    @Builder.Default
    private Integer failedCount = 0;

    @Column(name = "message", length = 1000)
    private String message;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}