-- ============================================================
-- V30 — HouseHunta Intelligence (HHI) — Extraction, SEO, Social
-- Extraction results, agent acquisitions, source links, SEO
-- articles/metadata, social posting, location content
-- ============================================================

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

-- ==================== LISTING SOURCE LINKS ====================
CREATE TABLE IF NOT EXISTS hh_listing_source_links (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    incoming_message_id BIGINT NOT NULL,
    extraction_result_id BIGINT,
    link_confidence DECIMAL(5,2),
    linked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_source_property (property_id, incoming_message_id),
    INDEX idx_source_message (incoming_message_id),
    INDEX idx_source_extraction (extraction_result_id),
    CONSTRAINT fk_source_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_source_message FOREIGN KEY (incoming_message_id) REFERENCES hh_incoming_messages(id) ON DELETE CASCADE,
    CONSTRAINT fk_source_extraction FOREIGN KEY (extraction_result_id) REFERENCES hh_listing_extraction_results(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SEO METADATA ====================
CREATE TABLE IF NOT EXISTS hh_seo_metadata (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    slug VARCHAR(300) UNIQUE,
    seo_title VARCHAR(300),
    meta_description TEXT,
    h1_heading VARCHAR(300),
    property_description_seo TEXT,
    canonical_url VARCHAR(500),
    og_title VARCHAR(300),
    og_description TEXT,
    og_image_url VARCHAR(500),
    structured_data_json TEXT,
    location_keywords JSON,
    internal_links_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_seo_property (property_id),
    INDEX idx_seo_slug (slug),
    CONSTRAINT fk_seo_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SEO ARTICLES ====================
CREATE TABLE IF NOT EXISTS hh_seo_articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT,
    title VARCHAR(500) NOT NULL,
    slug VARCHAR(300) UNIQUE,
    content LONGTEXT,
    excerpt VARCHAR(500),
    focus_keyword VARCHAR(200),
    meta_title VARCHAR(300),
    meta_description TEXT,
    og_title VARCHAR(300),
    og_description TEXT,
    canonical_url VARCHAR(500),
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT',
    ai_generated BOOLEAN DEFAULT TRUE,
    confidence_score DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    published_at TIMESTAMP NULL,
    INDEX idx_seo_articles_slug (slug),
    INDEX idx_seo_articles_status (status),
    INDEX idx_seo_articles_property (property_id),
    CONSTRAINT fk_seo_article_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== LOCATION CONTENT ====================
CREATE TABLE IF NOT EXISTS hh_location_content (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    location_id BIGINT,
    title VARCHAR(300) NOT NULL,
    slug VARCHAR(300) UNIQUE,
    meta_title VARCHAR(300),
    meta_description TEXT,
    h1_heading VARCHAR(300),
    content LONGTEXT,
    property_type VARCHAR(100),
    transaction_type VARCHAR(50),
    property_count INT DEFAULT 0,
    status ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED') DEFAULT 'DRAFT',
    ai_generated BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_location_content_slug (slug),
    INDEX idx_location_content_location (location_id),
    INDEX idx_location_content_type (property_type, transaction_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SOCIAL ACCOUNTS ====================
CREATE TABLE IF NOT EXISTS hh_social_accounts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    platform ENUM('FACEBOOK', 'INSTAGRAM', 'TIKTOK') NOT NULL,
    account_name VARCHAR(200),
    account_id_external VARCHAR(255),
    access_token_encrypted TEXT,
    refresh_token_encrypted TEXT,
    token_expires_at TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    config_json TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_social_platform_account (platform, account_id_external),
    INDEX idx_social_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SOCIAL POSTS ====================
CREATE TABLE IF NOT EXISTS hh_social_posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT,
    account_id BIGINT,
    platform ENUM('FACEBOOK', 'INSTAGRAM', 'TIKTOK') NOT NULL,
    post_type ENUM('FEED', 'STORY', 'VIDEO') DEFAULT 'FEED',
    caption TEXT,
    headline VARCHAR(500),
    hashtags JSON,
    call_to_action VARCHAR(255),
    media_urls_json TEXT,
    scheduled_at TIMESTAMP NULL,
    posted BOOLEAN DEFAULT FALSE,
    external_post_id VARCHAR(255),
    external_post_url VARCHAR(500),
    status ENUM('DRAFT', 'SCHEDULED', 'PUBLISHED', 'FAILED', 'SKIPPED') DEFAULT 'DRAFT',
    failure_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_social_posts_status (status),
    INDEX idx_social_posts_scheduled (scheduled_at),
    INDEX idx_social_posts_property (property_id),
    CONSTRAINT fk_social_post_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL,
    CONSTRAINT fk_social_post_account FOREIGN KEY (account_id) REFERENCES hh_social_accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SOCIAL PUBLICATION LOGS ====================
CREATE TABLE IF NOT EXISTS hh_social_publication_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    status ENUM('ATTEMPTED', 'SUCCESS', 'FAILED') NOT NULL,
    response_json TEXT,
    error_message TEXT,
    engagement_data JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_social_log_post (post_id),
    INDEX idx_social_log_created (created_at DESC),
    CONSTRAINT fk_social_log_post FOREIGN KEY (post_id) REFERENCES hh_social_posts(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

