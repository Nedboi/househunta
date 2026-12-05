package com.househunt.model.entity.tiktok;

import com.househunt.model.enums.tiktok.VideoProcessingJobStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "hh_tiktok_video_processing_jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiktokVideoProcessingJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "media_file_id", nullable = false)
    private Long mediaFileId;

    @Column(name = "download_job_id")
    private Long downloadJobId;

    @Column(name = "property_id")
    private Long propertyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private VideoProcessingJobStatus status = VideoProcessingJobStatus.PENDING;

    @Column(name = "step", length = 50)
    @Builder.Default
    private String step = "QUEUED";

    @Column(name = "progress_percent", nullable = false)
    @Builder.Default
    private Integer progressPercent = 0;

    @Column(name = "progress_message", length = 1000)
    private String progressMessage;

    @Column(name = "frames_extracted", nullable = false)
    @Builder.Default
    private Integer framesExtracted = 0;

    @Column(name = "audio_extracted", nullable = false)
    @Builder.Default
    private Boolean audioExtracted = false;

    @Column(name = "transcription", columnDefinition = "TEXT")
    private String transcription;

    @Column(name = "vision_analysis", columnDefinition = "TEXT")
    private String visionAnalysis;

    @Column(name = "property_details", columnDefinition = "TEXT")
    private String propertyDetails;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "attempt_count", nullable = false)
    @Builder.Default
    private Integer attemptCount = 0;

    @Column(name = "max_attempts", nullable = false)
    @Builder.Default
    private Integer maxAttempts = 3;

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

    @Transient
    private List<String> framePaths;

    @Transient
    private String audioPath;

    public void markProcessing() {
        this.status = VideoProcessingJobStatus.PROCESSING;
        this.startedAt = LocalDateTime.now();
        this.attemptCount = this.attemptCount == null ? 1 : this.attemptCount + 1;
    }

    public void markCompleted() {
        this.status = VideoProcessingJobStatus.COMPLETED;
        this.progressPercent = 100;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        this.status = VideoProcessingJobStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }
}
