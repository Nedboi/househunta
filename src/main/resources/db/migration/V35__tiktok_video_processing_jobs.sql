-- ============================================================
-- V35 — TikTok Video Processing Jobs (Step 4: AI Video Processing)
-- ============================================================

CREATE TABLE IF NOT EXISTS hh_tiktok_video_processing_jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    media_file_id BIGINT NOT NULL,
    download_job_id BIGINT,
    property_id BIGINT,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    step VARCHAR(50) DEFAULT 'QUEUED',
    progress_percent INT NOT NULL DEFAULT 0,
    progress_message VARCHAR(1000),
    frames_extracted INT NOT NULL DEFAULT 0,
    audio_extracted BOOLEAN NOT NULL DEFAULT FALSE,
    transcription TEXT,
    vision_analysis TEXT,
    property_details TEXT,
    error_message TEXT,
    attempt_count INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 3,
    scheduled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tiktok_video_job_status (status, scheduled_at),
    INDEX idx_tiktok_video_job_media (media_file_id),
    CONSTRAINT fk_tiktok_video_job_media FOREIGN KEY (media_file_id) REFERENCES hh_tiktok_media_files(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
