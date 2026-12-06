package com.househunt.model.entity;

import com.househunt.model.enums.IngestionMethod;
import com.househunt.model.enums.SocialIngestionStatus;
import com.househunt.model.enums.SocialPlatform;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * A queued/processed social URL ingestion job. A job is only COMPLETED once
 * real records have been retrieved, validated and saved.
 */
@Entity
@Table(name = "social_ingestion_jobs", indexes = {
        @Index(name = "idx_social_job_status", columnList = "status"),
        @Index(name = "idx_social_job_platform", columnList = "platform")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_social_job_url", columnNames = { "source_url" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocialIngestionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_url", length = 1000, nullable = false)
    private String sourceUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", length = 20)
    private SocialPlatform platform;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    @Builder.Default
    private SocialIngestionStatus status = SocialIngestionStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 20)
    private IngestionMethod method;

    @Column(name = "attempts")
    @Builder.Default
    private Integer attempts = 0;

    @Column(name = "max_attempts")
    @Builder.Default
    private Integer maxAttempts = 3;

    @Column(name = "records_found")
    @Builder.Default
    private Integer recordsFound = 0;

    @Column(name = "records_saved")
    @Builder.Default
    private Integer recordsSaved = 0;

    @Column(name = "duplicates")
    @Builder.Default
    private Integer duplicates = 0;

    @Column(name = "message", length = 2000)
    private String message;

    @Column(name = "external_job_id", length = 120)
    private String externalJobId;

    @Column(name = "request_json", columnDefinition = "JSON")
    private String requestJson;

    @Column(name = "result_json", columnDefinition = "JSON")
    private String resultJson;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}