package com.househunt.model.entity.tiktok;

import com.househunt.model.enums.tiktok.DownloadBackend;
import com.househunt.model.enums.tiktok.DownloadJobStatus;
import com.househunt.model.enums.tiktok.DownloadJobType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "hh_tiktok_download_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiktokMediaAcquisitionJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", nullable = false, length = 20)
    private DownloadJobType jobType;

    @Enumerated(EnumType.STRING)
    @Column(name = "backend", nullable = false, length = 20)
    @Builder.Default
    private DownloadBackend backend = DownloadBackend.YT_DLP;

    @Column(name = "target_url", nullable = false, length = 2000)
    private String targetUrl;

    @Column(name = "target_username", length = 255)
    private String targetUsername;

    @Column(name = "target_post_id", length = 100)
    private String targetPostId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private DownloadJobStatus status = DownloadJobStatus.PENDING;

    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 10;

    @Column(name = "attempt_count", nullable = false)
    @Builder.Default
    private Integer attemptCount = 0;

    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private Integer maxAttempts = 3;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "result_json", columnDefinition = "TEXT")
    private String resultJson;

    @Column(name = "progress_percent", nullable = false)
    @Builder.Default
    private Integer progressPercent = 0;

    @Column(name = "progress_message", length = 1000)
    private String progressMessage;

    @Column(name = "total_files", nullable = false)
    @Builder.Default
    private Integer totalFiles = 0;

    @Column(name = "completed_files", nullable = false)
    @Builder.Default
    private Integer completedFiles = 0;

    @Column(name = "total_bytes")
    private Long totalBytes;

    @Column(name = "scheduled_at", nullable = false)
    @Builder.Default
    private LocalDateTime scheduledAt = LocalDateTime.now();

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public void markProcessing() {
        this.status = DownloadJobStatus.PROCESSING;
        this.startedAt = LocalDateTime.now();
        this.attemptCount = this.attemptCount == null ? 1 : this.attemptCount + 1;
    }

    public void markCompleted() {
        this.status = DownloadJobStatus.COMPLETED;
        this.progressPercent = 100;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        this.status = DownloadJobStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }

    public void markCancelled() {
        this.status = DownloadJobStatus.CANCELLED;
        this.completedAt = LocalDateTime.now();
    }
}
