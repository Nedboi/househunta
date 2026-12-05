package com.househunt.model.entity.tiktok;

import com.househunt.model.enums.tiktok.MediaType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hh_tiktok_media_files")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TiktokMediaFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "download_job_id", nullable = false)
    private TiktokMediaAcquisitionJob downloadJob;

    @Column(name = "post_id", length = 100)
    private String postId;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", nullable = false, length = 30)
    private MediaType mediaType;

    @Column(name = "original_url", length = 2000)
    private String originalUrl;

    @Column(name = "cdn_url", length = 2000)
    private String cdnUrl;

    @Column(name = "storage_path", nullable = false, length = 2000)
    private String storagePath;

    @Column(name = "storage_url", length = 2000)
    private String storageUrl;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "mime_type", length = 100)
    private String mimeType;

    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "uploader", length = 255)
    private String uploader;

    @Column(name = "uploader_id", length = 100)
    private String uploaderId;

    @Column(name = "upload_date")
    private LocalDate uploadDate;

    @Column(name = "view_count")
    private Long viewCount;

    @Column(name = "like_count")
    private Long likeCount;

    @Column(name = "comment_count")
    private Long commentCount;

    @Column(name = "is_duplicate", nullable = false)
    @Builder.Default
    private Boolean isDuplicate = false;

    @Column(name = "duplicate_of_file_id")
    private Long duplicateOfFileId;

    @Column(name = "authorization_verified", nullable = false)
    @Builder.Default
    private Boolean authorizationVerified = false;

    @Column(name = "downloaded_at")
    private LocalDateTime downloadedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public void markDownloaded(LocalDateTime downloadedAt) {
        this.downloadedAt = downloadedAt;
        this.authorizationVerified = true;
    }
}
