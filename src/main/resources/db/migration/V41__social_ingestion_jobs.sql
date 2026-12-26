-- ============================================================
-- V41: Social URL ingestion jobs
-- ============================================================
CREATE TABLE IF NOT EXISTS social_ingestion_jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    source_url VARCHAR(1000) NOT NULL,
    platform VARCHAR(20),
    status VARCHAR(30) DEFAULT 'PENDING',
    method VARCHAR(20),
    attempts INT DEFAULT 0,
    max_attempts INT DEFAULT 3,
    records_found INT DEFAULT 0,
    records_saved INT DEFAULT 0,
    duplicates INT DEFAULT 0,
    message VARCHAR(2000),
    external_job_id VARCHAR(120),
    request_json JSON,
    result_json JSON,
    started_at DATETIME,
    finished_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_social_job_url (source_url),
    KEY idx_social_job_status (status),
    KEY idx_social_job_platform (platform)
);

