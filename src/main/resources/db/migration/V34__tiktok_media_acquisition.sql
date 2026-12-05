-- ============================================================
-- V34 — TikTok Media Acquisition (HouseHunta Donor Integration)
-- Download jobs, media files, discovery targets, and quota tracking
-- ============================================================

-- ==================== TIKTOK DOWNLOAD JOBS ====================
CREATE TABLE IF NOT EXISTS hh_tiktok_download_jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_type ENUM('VIDEO', 'PROFILE', 'CAROUSEL', 'THUMBNAIL', 'METADATA') NOT NULL,
    backend ENUM('YT_DLP', 'TT_DLP', 'RAPIDOK') NOT NULL DEFAULT 'YT_DLP',
    target_url VARCHAR(2000) NOT NULL,
    target_username VARCHAR(255),
    target_post_id VARCHAR(100),
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    priority INT NOT NULL DEFAULT 10,
    attempt_count INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 3,
    error_message TEXT,
    result_json TEXT,
    progress_percent INT NOT NULL DEFAULT 0,
    progress_message VARCHAR(1000),
    total_files INT NOT NULL DEFAULT 0,
    completed_files INT NOT NULL DEFAULT 0,
    total_bytes BIGINT,
    scheduled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tiktok_job_status (status, scheduled_at),
    INDEX idx_tiktok_job_type (job_type, status),
    INDEX idx_tiktok_job_username (target_username, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== TIKTOK MEDIA FILES ====================
CREATE TABLE IF NOT EXISTS hh_tiktok_media_files (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    download_job_id BIGINT NOT NULL,
    post_id VARCHAR(100),
    media_type ENUM('VIDEO', 'IMAGE', 'CAROUSEL_ITEM', 'THUMBNAIL', 'AUDIO') NOT NULL,
    original_url VARCHAR(2000),
    cdn_url VARCHAR(2000),
    storage_path VARCHAR(2000) NOT NULL,
    storage_url VARCHAR(2000),
    file_size_bytes BIGINT,
    mime_type VARCHAR(100),
    duration_seconds INT,
    width INT,
    height INT,
    description TEXT,
    uploader VARCHAR(255),
    uploader_id VARCHAR(100),
    upload_date DATE,
    view_count BIGINT,
    like_count BIGINT,
    comment_count BIGINT,
    is_duplicate BOOLEAN NOT NULL DEFAULT FALSE,
    duplicate_of_file_id BIGINT,
    authorization_verified BOOLEAN NOT NULL DEFAULT FALSE,
    downloaded_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tiktok_media_job (download_job_id),
    INDEX idx_tiktok_media_post (post_id),
    INDEX idx_tiktok_media_type (media_type),
    INDEX idx_tiktok_media_upload_date (upload_date),
    INDEX idx_tiktok_media_duplicate (is_duplicate),
    CONSTRAINT fk_tiktok_media_job FOREIGN KEY (download_job_id) REFERENCES hh_tiktok_download_jobs(id) ON DELETE CASCADE,
    CONSTRAINT fk_tiktok_media_duplicate FOREIGN KEY (duplicate_of_file_id) REFERENCES hh_tiktok_media_files(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== TIKTOK DISCOVERY TARGETS ====================
CREATE TABLE IF NOT EXISTS hh_tiktok_discovery_targets (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    target_type ENUM('USERNAME', 'HASHTAG', 'KEYWORD', 'URL', 'MANUAL') NOT NULL,
    target_value VARCHAR(2000) NOT NULL,
    provider ENUM('RESEARCH_API', 'MANUAL', 'OTHER') NOT NULL DEFAULT 'MANUAL',
    region_code VARCHAR(10),
    date_from DATE,
    date_to DATE,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    videos_found INT NOT NULL DEFAULT 0,
    videos_downloaded INT NOT NULL DEFAULT 0,
    last_cursor VARCHAR(500),
    next_cursor VARCHAR(500),
    has_more BOOLEAN NOT NULL DEFAULT FALSE,
    error_message TEXT,
    researched_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tiktok_discovery_status (status),
    INDEX idx_tiktok_discovery_type (target_type, status),
    INDEX idx_tiktok_discovery_provider (provider, status),
    UNIQUE KEY uk_tiktok_discovery_target (target_type, target_value, provider)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== TIKTOK DOWNLOAD QUOTA / RATE TRACKING ====================
CREATE TABLE IF NOT EXISTS hh_tiktok_download_quota (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quota_date DATE NOT NULL UNIQUE,
    requests_count INT NOT NULL DEFAULT 0,
    downloads_count INT NOT NULL DEFAULT 0,
    bytes_downloaded BIGINT NOT NULL DEFAULT 0,
    errors_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_tiktok_quota_date (quota_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed default quota row for today
INSERT IGNORE INTO hh_tiktok_download_quota (quota_date) VALUES (CURDATE());
