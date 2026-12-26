-- ============================================================
-- V29 — HouseHunta Intelligence (HHI) Core Tables
-- Acquisition sources, incoming messages, attachments, job queue,
-- AI provider configuration, prompt versioning, system settings
-- ============================================================

-- ==================== AI PROVIDERS ====================
CREATE TABLE IF NOT EXISTS hh_ai_providers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    provider_type VARCHAR(50) NOT NULL,
    api_endpoint VARCHAR(500),
    api_key_encrypted TEXT,
    model_name VARCHAR(200),
    is_active BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 0,
    config_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_providers_name (name),
    INDEX idx_ai_providers_active (is_active, priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI PROMPTS (versioned) ====================
CREATE TABLE IF NOT EXISTS hh_ai_prompts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    worker_name VARCHAR(100) NOT NULL,
    version VARCHAR(50) NOT NULL,
    system_prompt TEXT NOT NULL,
    user_prompt_template TEXT NOT NULL,
    output_schema_json TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_prompts_worker_version (worker_name, version),
    INDEX idx_ai_prompts_active (is_active, worker_name),
    CONSTRAINT fk_ai_prompts_created_by FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI SETTINGS ====================
CREATE TABLE IF NOT EXISTS hh_ai_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value TEXT,
    setting_type VARCHAR(50) DEFAULT 'STRING',
    description TEXT,
    is_encrypted BOOLEAN DEFAULT FALSE,
    category VARCHAR(50) DEFAULT 'general',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ai_settings_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Default settings
INSERT IGNORE INTO hh_ai_settings (setting_key, setting_value, description, category) VALUES
    ('publishing_mode', 'HYBRID', 'Publishing mode: AUTOMATIC, APPROVAL_REQUIRED, or HYBRID', 'publishing'),
    ('confidence_threshold_auto_publish', '0.85', 'Minimum AI confidence score for automatic publishing', 'publishing'),
    ('confidence_threshold_review', '0.50', 'Minimum AI confidence score to avoid rejection', 'publishing'),
    ('social_posting_daily_limit', '10', 'Maximum social media posts per day', 'social'),
    ('social_preferred_time', '{"facebook":"18:00","instagram":"12:00","tiktok":"19:00"}', 'Preferred posting times per platform', 'social'),
    ('sitemap_enabled', 'true', 'Enable XML sitemap generation', 'seo'),
    ('location_pages_min_properties', '5', 'Minimum properties needed for a location landing page', 'seo'),
    ('duplicate_detection_threshold', '0.80', 'Similarity threshold for duplicate detection', 'duplicates'),
    ('openai_model', 'gpt-4o-mini', 'OpenAI model for AI workers', 'ai'),
    ('openai_max_tokens', '4000', 'Max tokens for OpenAI completions', 'ai'),
    ('openai_temperature', '0.3', 'Temperature for extraction tasks', 'ai'),
    ('whatsapp_webhook_secret', '', 'Webhook secret for WhatsApp message verification', 'whatsapp');

-- ==================== ACQUISITION SOURCES ====================
CREATE TABLE IF NOT EXISTS hh_ai_sources (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_name VARCHAR(200) NOT NULL,
    source_type ENUM('WHATSAPP_GROUP', 'WHATSAPP_CHANNEL', 'WHATSAPP_DM', 'AGENT_SUBMISSION', 'MANUAL_FORWARD') NOT NULL,
    whatsapp_number VARCHAR(20),
    group_identifier VARCHAR(100),
    display_name VARCHAR(200),
    is_active BOOLEAN DEFAULT TRUE,
    config_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_sources_group (group_identifier),
    INDEX idx_ai_sources_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== INCOMING MESSAGES ====================
CREATE TABLE IF NOT EXISTS hh_incoming_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    source_id BIGINT NOT NULL,
    source_message_id VARCHAR(255) NOT NULL,
    sender_phone_e164 VARCHAR(20),
    message_text TEXT,
    message_timestamp DATETIME,
    received_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    classification_status ENUM('PENDING', 'CLASSIFIED', 'FAILED') DEFAULT 'PENDING',
    message_type ENUM('RENTAL', 'SALE', 'SHORTLET', 'COMMERCIAL', 'LAND', 'DEVELOPMENT', 'PROPERTY_MANAGEMENT', 'DUPLICATE', 'NON_PROPERTY') DEFAULT NULL,
    classification_confidence DECIMAL(5,2) DEFAULT NULL,
    classification_details JSON,
    processing_status ENUM('PENDING', 'PROCESSING', 'CLASSIFIED', 'AGENT_ONBOARDED', 'EXTRACTION_DONE', 'DUPLICATE_CHECKED', 'VALIDATED', 'PUBLISHED', 'REJECTED', 'FAILED') DEFAULT 'PENDING',
    is_property_ad BOOLEAN DEFAULT FALSE,
    rejection_reason VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_incoming_source_msg (source_id, source_message_id),
    INDEX idx_incoming_status (processing_status),
    INDEX idx_incoming_classification (classification_status),
    INDEX idx_incoming_sender (sender_phone_e164),
    INDEX idx_incoming_received (received_at DESC),
    CONSTRAINT fk_incoming_source FOREIGN KEY (source_id) REFERENCES hh_ai_sources(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== MESSAGE ATTACHMENTS ====================
CREATE TABLE IF NOT EXISTS hh_message_attachments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    incoming_message_id BIGINT NOT NULL,
    attachment_type ENUM('IMAGE', 'VIDEO', 'DOCUMENT') NOT NULL,
    file_url VARCHAR(500) NOT NULL,
    file_size_bytes BIGINT,
    mime_type VARCHAR(100),
    sha256_hash VARCHAR(64),
    ai_caption VARCHAR(500),
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_attachment_message (incoming_message_id),
    INDEX idx_attachment_hash (sha256_hash),
    CONSTRAINT fk_attachment_message FOREIGN KEY (incoming_message_id) REFERENCES hh_incoming_messages(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI PROCESSING JOBS (queue) ====================
-- ==================== AGENT ACQUISITIONS ====================
CREATE TABLE IF NOT EXISTS hh_agent_acquisitions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT UNIQUE,
    agent_id BIGINT UNIQUE,
    whatsapp_number_e164 VARCHAR(20) NOT NULL,
    username VARCHAR(100) UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    company_name VARCHAR(200),
    email VARCHAR(255),
    acquisition_source ENUM('WHATSAPP', 'MANUAL', 'IMPORT') DEFAULT 'WHATSAPP',
    first_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_message_at TIMESTAMP NULL,
    account_status ENUM('PROVISIONED', 'PENDING_ACTIVATION', 'ACTIVATED', 'REJECTED') DEFAULT 'PROVISIONED',
    activation_token VARCHAR(255) UNIQUE,
    activation_expires_at TIMESTAMP NULL,
    invited_via ENUM('WHATSAPP', 'EMAIL', 'ADMIN_QUEUE') DEFAULT 'ADMIN_QUEUE',
    invitation_sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_agent_acc_phone (whatsapp_number_e164),
    INDEX idx_agent_acc_status (account_status),
    INDEX idx_agent_acc_token (activation_token),
    CONSTRAINT fk_agent_acc_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_agent_acc_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== LISTING EXTRACTION RESULTS ====================
CREATE TABLE IF NOT EXISTS hh_listing_extraction_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    incoming_message_id BIGINT NOT NULL,
    agent_acquisition_id BIGINT,
    ai_provider_used VARCHAR(100),
    raw_extraction_json TEXT,
    confidence_score DECIMAL(5,2),
    overall_confidence DECIMAL(5,2),
    extracted_fields JSON,
    property_type_extracted VARCHAR(100),
    transaction_type_extracted VARCHAR(50),
    bedrooms_extracted INT,
    bathrooms_extracted DECIMAL(5,2),
    price_extracted DECIMAL(16,2),
    currency_extracted VARCHAR(10),
    location_extracted JSON,
    validation_issues JSON,
    is_duplicate BOOLEAN DEFAULT FALSE,
    duplicate_of_listing_id BIGINT,
    duplicate_confidence DECIMAL(5,2),
    status ENUM('EXTRACTED', 'VALIDATED', 'PENDING_REVIEW', 'REJECTED') DEFAULT 'EXTRACTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_extraction_message (incoming_message_id),
    INDEX idx_extraction_agent (agent_acquisition_id),
    INDEX idx_extraction_status (status),
    INDEX idx_extraction_duplicate (is_duplicate),
    CONSTRAINT fk_extraction_message FOREIGN KEY (incoming_message_id) REFERENCES hh_incoming_messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_extraction_agent FOREIGN KEY (agent_acquisition_id) REFERENCES hh_agent_acquisitions(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS hh_ai_processing_jobs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    job_type VARCHAR(100) NOT NULL,
    incoming_message_id BIGINT NULL,
    extraction_result_id BIGINT NULL,
    agent_acquisition_id BIGINT NULL,
    property_id BIGINT NULL,
    priority INT DEFAULT 10,
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED', 'CANCELLED') DEFAULT 'PENDING',
    attempt_count INT DEFAULT 0,
    max_attempts INT DEFAULT 3,
    error_message TEXT,
    result_json TEXT,
    scheduled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_jobs_status_priority (status, priority, scheduled_at),
    INDEX idx_jobs_message (incoming_message_id),
    INDEX idx_jobs_type (job_type),
    CONSTRAINT fk_job_message FOREIGN KEY (incoming_message_id) REFERENCES hh_incoming_messages(id) ON DELETE SET NULL,
    CONSTRAINT fk_job_extraction FOREIGN KEY (extraction_result_id) REFERENCES hh_listing_extraction_results(id) ON DELETE SET NULL,
    CONSTRAINT fk_job_agent_acc FOREIGN KEY (agent_acquisition_id) REFERENCES hh_agent_acquisitions(id) ON DELETE SET NULL,
    CONSTRAINT fk_job_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI WORKER LOGS ====================
CREATE TABLE IF NOT EXISTS hh_ai_worker_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    worker_name VARCHAR(100) NOT NULL,
    job_id BIGINT NULL,
    status ENUM('SUCCESS', 'FAILURE', 'RETRY') NOT NULL,
    message TEXT,
    execution_time_ms INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_worker_logs_worker (worker_name, created_at DESC),
    INDEX idx_worker_logs_status (status, created_at DESC),
    CONSTRAINT fk_worker_log_job FOREIGN KEY (job_id) REFERENCES hh_ai_processing_jobs(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
