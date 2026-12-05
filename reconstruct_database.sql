-- ============================================================
-- HOUSEHUNT DATABASE RECONSTRUCTION SCRIPT
-- Database: househunta
-- Purpose: Complete database reconstruction from migrations and entities
-- ============================================================

-- Create database
CREATE DATABASE IF NOT EXISTS househunta 
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE househunta;

-- ============================================================
-- USERS TABLE (V1 base, V10 enhancements, V20 whatsapp opt-out)
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'TENANT',
    auth_provider VARCHAR(255) NOT NULL DEFAULT 'LOCAL',
    provider_id VARCHAR(255),
    oauth_access_token TEXT,
    oauth_refresh_token TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_agent_active BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    whatsapp_number VARCHAR(20),
    whatsapp_opt_in BOOLEAN DEFAULT FALSE,
    whatsapp_opt_out BOOLEAN NOT NULL DEFAULT FALSE,
    whatsapp_consent_at TIMESTAMP NULL,
    whatsapp_consent_version VARCHAR(20) NULL,
    property_alerts_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    token_version INT DEFAULT 0,
    last_active_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (is_active),
    INDEX idx_users_deleted (is_deleted),
    INDEX idx_users_whatsapp_opt_out (whatsapp_opt_out),
    INDEX idx_users_whatsapp_number_opt_out (whatsapp_number, whatsapp_opt_out),
    INDEX idx_users_last_active (last_active_at DESC),
    INDEX idx_users_online (is_active, last_active_at),
    INDEX idx_users_agent_active (is_agent_active),
    CONSTRAINT fk_users_deleted_by FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 2. LOCATIONS TABLE (V2 location-based filtering)
-- ============================================================
CREATE TABLE IF NOT EXISTS locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL DEFAULT 'Nigeria',
    parent_id BIGINT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_location_parent FOREIGN KEY (parent_id) REFERENCES locations(id) ON DELETE SET NULL,
    INDEX idx_location_parent (parent_id),
    INDEX idx_location_city (city),
    INDEX idx_location_state (state),
    INDEX idx_location_active (is_active),
    INDEX idx_locations_active_state_city (is_active, state, city),
    INDEX idx_locations_hierarchy (parent_id, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 3. LANDLORD_PROFILES TABLE (V1, V6 soft delete, V26b metrics)
-- ============================================================
CREATE TABLE IF NOT EXISTS landlord_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    company_name VARCHAR(255),
    business_license VARCHAR(100),
    business_license_url VARCHAR(500),
    kyc_document_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_status VARCHAR(50) DEFAULT 'PENDING',
    profile_image_url VARCHAR(500),
    bio TEXT,
    total_properties INT DEFAULT 0,
    total_matches INT DEFAULT 0,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_landlord_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_landlord_profiles_deleted_by FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_landlord_profiles_user (user_id),
    INDEX idx_landlord_profiles_verified (is_verified),
    INDEX idx_landlord_profiles_kyc (kyc_status),
    INDEX idx_landlord_profiles_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 4. TENANT_PROFILES TABLE (V1, V6 soft delete, V17 budget, V21 response time, V26b metrics)
-- ============================================================
CREATE TABLE IF NOT EXISTS tenant_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(50) NOT NULL,
    marital_status VARCHAR(50) NOT NULL DEFAULT 'SINGLE',
    employment_type VARCHAR(50) NOT NULL,
    employer_name VARCHAR(255),
    job_title VARCHAR(255),
    income_range VARCHAR(50) NOT NULL,
    income_verified BOOLEAN DEFAULT FALSE,
    min_budget INT NULL,
    max_budget INT NULL,
    move_in_date DATE NULL,
    education_level VARCHAR(50) NOT NULL,
    rental_history_years INT DEFAULT 0,
    previous_landlord_contact VARCHAR(500),
    has_eviction_history BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_document_url VARCHAR(500),
    kyc_status VARCHAR(50) DEFAULT 'PENDING',
    profile_completeness_score INT DEFAULT 0,
    notify_on_new_property BOOLEAN NOT NULL DEFAULT TRUE,
    avg_response_time_hours DECIMAL(10,2),
    total_responses INT DEFAULT 0,
    last_response_at DATETIME,
    total_swipes INT DEFAULT 0,
    total_applications INT DEFAULT 0,
    total_matches INT DEFAULT 0,
    bio TEXT,
    profile_image_url VARCHAR(500),
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tenant_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_tenant_profiles_deleted_by FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_tenant_profiles_user (user_id),
    INDEX idx_tenant_profiles_gender (gender),
    INDEX idx_tenant_profiles_marital_status (marital_status),
    INDEX idx_tenant_profiles_employment_type (employment_type),
    INDEX idx_tenant_profiles_income_range (income_range),
    INDEX idx_tenant_profiles_education_level (education_level),
    INDEX idx_tenant_profiles_verified (is_verified),
    INDEX idx_tenant_profiles_kyc (kyc_status),
    INDEX idx_tenant_profiles_deleted (is_deleted),
    INDEX idx_tenant_profiles_age (date_of_birth),
    INDEX idx_tenant_profiles_income (income_range),
    INDEX idx_tenant_profiles_budget (min_budget, max_budget),
    INDEX idx_tenant_profiles_move_in_date (move_in_date),
    INDEX idx_tenant_profiles_avg_response_time (avg_response_time_hours),
    INDEX idx_tenant_profiles_response_tracking (total_responses, last_response_at),
    INDEX idx_tenant_filter_covering (marital_status, employment_type, education_level, income_range, is_verified, is_deleted),
    INDEX idx_tenant_filter_with_birth (marital_status, employment_type, education_level, income_range, is_verified, is_deleted, date_of_birth),
    INDEX idx_tenant_profiles_active_verified (is_verified, date_of_birth),
    INDEX idx_tenant_profiles_id (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 5. PROPERTIES TABLE (V1, V7 search index, V10 match count)
-- ============================================================
CREATE TABLE IF NOT EXISTS properties (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    property_type VARCHAR(50) NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    bedrooms INT NOT NULL DEFAULT 0,
    bathrooms DECIMAL(3, 1) NOT NULL DEFAULT 1.0,
    square_feet INT,
    rent_amount DECIMAL(10, 2) NOT NULL,
    deposit_amount DECIMAL(10, 2) DEFAULT 0.00,
    amenities JSON,
    has_parking BOOLEAN DEFAULT FALSE,
    has_ac BOOLEAN DEFAULT FALSE,
    has_furnished BOOLEAN DEFAULT FALSE,
    pet_friendly BOOLEAN DEFAULT FALSE,
    images JSON,
    virtual_tour_url VARCHAR(500),
    is_available BOOLEAN DEFAULT TRUE,
    max_matches INT DEFAULT 10,
    current_matches INT DEFAULT 0,
    total_applications INT DEFAULT 0,
    pending_applications INT DEFAULT 0,
    available_from DATE,
    listing_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    application_deadline DATE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_properties_deleted_by FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_properties_landlord (landlord_id),
    INDEX idx_properties_city (city),
    INDEX idx_properties_state (state),
    INDEX idx_properties_type (property_type),
    INDEX idx_properties_status (listing_status),
    INDEX idx_properties_available (is_available),
    INDEX idx_properties_rent (rent_amount),
    INDEX idx_properties_deleted (is_deleted),
    INDEX idx_properties_landlord_status (landlord_id, is_available, listing_status),
    INDEX idx_properties_search (is_available, listing_status, is_deleted, rent_amount, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. PROPERTY_IMAGES TABLE (V10)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    display_order INT DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_image_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    INDEX idx_property_images_property (property_id),
    INDEX idx_property_images_primary (property_id, is_primary),
    INDEX idx_property_images_order (property_id, display_order),
    CONSTRAINT chk_display_order CHECK (display_order >= 0 AND display_order <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. PROPERTY_APPLICATIONS TABLE (V4, V6 soft delete, V10 match_id)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'APPLIED',
    cover_letter TEXT,
    move_in_date DATETIME,
    lease_duration_months INT,
    matched_at TIMESTAMP NULL,
    match_id BIGINT NULL,
    tenant_profile_snapshot JSON NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    withdrawn_at TIMESTAMP NULL,
    withdrawal_reason VARCHAR(255),
    expires_at TIMESTAMP NULL,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_application_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_application_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_property_applications_unique UNIQUE (property_id, tenant_id),
    INDEX idx_pa_property (property_id),
    INDEX idx_pa_status (status),
    INDEX idx_pa_property_status (property_id, status),
    INDEX idx_pa_tenant (tenant_id),
    INDEX idx_pa_applied_at (applied_at DESC),
    INDEX idx_property_applications_tenant_id (tenant_id),
    INDEX idx_property_applications_property_status (property_id, status),
    INDEX idx_property_applications_tenant (tenant_id, status, applied_at DESC),
    INDEX idx_property_applications_property (property_id, status, applied_at DESC),
    INDEX idx_applications_status_landlord (property_id, status, is_deleted, applied_at DESC),
    INDEX idx_applications_landlord_status (property_id, status, is_deleted),
    INDEX idx_applications_match (match_id),
    INDEX idx_property_applications_status_created (status, applied_at DESC),
    INDEX idx_property_applications_property_tenant (property_id, tenant_id, status),
    INDEX idx_pa_soft_delete (property_id, is_deleted, applied_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 8. SWIPE_ACTIONS TABLE (V1, V10 soft delete, V26b re-swipe)
-- ============================================================
CREATE TABLE IF NOT EXISTS swipe_actions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    swipe_direction VARCHAR(50) NOT NULL,
    swipe_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_date DATE NOT NULL DEFAULT (DATE(created_at)),
    swipe_batch_id VARCHAR(36) NULL,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    CONSTRAINT fk_swipe_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_swipe_actions_batch (property_id, landlord_id, tenant_id, swipe_direction, swipe_batch_id),
    INDEX idx_swipe_actions_landlord (landlord_id),
    INDEX idx_swipe_actions_tenant (tenant_id),
    INDEX idx_swipe_actions_property (property_id),
    INDEX idx_swipe_actions_landlord_property (landlord_id, property_id),
    INDEX idx_swipe_actions_direction (swipe_direction),
    INDEX idx_swipe_actions_created_at (created_at DESC),
    INDEX idx_swipe_actions_active (property_id, landlord_id, tenant_id, is_deleted),
    INDEX idx_swipe_actions_deleted (is_deleted),
    INDEX idx_swipe_actions_landlord_created (landlord_id, created_at DESC),
    INDEX idx_swipe_actions_tenant_created (tenant_id, created_at DESC),
    INDEX idx_swipe_actions_property_landlord (property_id, landlord_id),
    INDEX idx_swipe_actions_re_swipe_check (property_id, landlord_id, tenant_id, swipe_direction, created_at DESC),
    INDEX idx_swipe_actions_re_swipe_check_2 (property_id, landlord_id, tenant_id, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 9. SWIPE_MATCHES TABLE (V1, V10 expiration, V26b conversation_id)
-- ============================================================
CREATE TABLE IF NOT EXISTS swipe_matches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    match_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMP NULL,
    expired_at TIMESTAMP NULL,
    conversation_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT,
    matched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    unmatched_at TIMESTAMP NULL,
    CONSTRAINT fk_match_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_swipe_matches_property (property_id),
    INDEX idx_swipe_matches_landlord (landlord_id),
    INDEX idx_swipe_matches_tenant (tenant_id),
    INDEX idx_swipe_matches_status (match_status),
    INDEX idx_swipe_matches_landlord_tenant (landlord_id, tenant_id),
    INDEX idx_swipe_matches_property_landlord_tenant (property_id, landlord_id, tenant_id),
    INDEX idx_swipe_matches_lookup (property_id, landlord_id, tenant_id, match_status),
    INDEX idx_swipe_matches_expires (expires_at, match_status),
    INDEX idx_swipe_matches_active (match_status, created_at DESC),
    INDEX idx_swipe_matches_expiration (match_status, expires_at),
    INDEX idx_swipe_matches_user_lookup (landlord_id, tenant_id, match_status, created_at DESC),
    INDEX idx_swipe_matches_property_lookup (property_id, match_status, created_at DESC),
    INDEX idx_swipe_matches_conversation (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 10. CONVERSATIONS TABLE (V1, V10 match_id, V11, V26b last_message)
-- ============================================================
CREATE TABLE IF NOT EXISTS conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    match_id BIGINT NULL,
    agent_id BIGINT NULL,
    last_message_at DATETIME NULL,
    last_message_preview VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_conversation_user1 FOREIGN KEY (user1_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_user2 FOREIGN KEY (user2_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_conversation_type CHECK (match_id IS NOT NULL OR (user1_id IS NOT NULL AND user2_id IS NOT NULL)),
    INDEX idx_conversations_user1 (user1_id),
    INDEX idx_conversations_user2 (user2_id),
    INDEX idx_conversations_users (user1_id, user2_id),
    INDEX idx_conversations_match (match_id),
    INDEX idx_conversations_agent (agent_id),
    INDEX idx_conversations_agent_users (agent_id, user1_id, user2_id),
    INDEX idx_conversations_last_message (last_message_at DESC),
    INDEX idx_conversations_user_active (user1_id, user2_id, last_message_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 11. MESSAGES TABLE (V1, V10 message_type/metadata, V26b read_at)
-- ============================================================
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    message_type VARCHAR(50) DEFAULT 'TEXT',
    metadata JSON NULL,
    attachment_url VARCHAR(500),
    is_read BOOLEAN DEFAULT FALSE,
    read_at DATETIME NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    message_date DATE NOT NULL DEFAULT (DATE(created_at)),
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_conversation (conversation_id),
    INDEX idx_messages_sender (sender_id),
    INDEX idx_messages_created_at (created_at DESC),
    INDEX idx_messages_conversation_read (conversation_id, is_read),
    INDEX idx_messages_conversation_time (conversation_id, created_at DESC),
    INDEX idx_messages_sender_read (sender_id, is_read, created_at DESC),
    INDEX idx_messages_conversation_order (conversation_id, created_at DESC),
    INDEX idx_msg_unread (conversation_id, is_read, created_at DESC),
    INDEX idx_msg_unread_count (is_read, conversation_id),
    INDEX idx_messages_read_status (conversation_id, is_read, read_at),
    INDEX idx_messages_chat_pagination (conversation_id, created_at DESC, id, sender_id, content(100))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 12. SOCIAL_PROFILES TABLE (V1, V7 unique constraint)
-- ============================================================
CREATE TABLE IF NOT EXISTS social_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    platform VARCHAR(50) NOT NULL,
    profile_url VARCHAR(500) NOT NULL,
    is_verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP NULL,
    linked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_social_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_social_profile_user_platform UNIQUE (user_id, platform),
    INDEX idx_social_profiles_user (user_id),
    INDEX idx_social_profiles_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 13. BLOCKED_USERS TABLE (V10, V11, V12)
-- ============================================================
CREATE TABLE IF NOT EXISTS blocked_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    reason VARCHAR(500),
    blocked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_blocked_users_blocker FOREIGN KEY (blocker_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_blocked_users_blocked FOREIGN KEY (blocked_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_blocker_blocked (blocker_id, blocked_id),
    INDEX idx_blocked_users_blocker (blocker_id),
    INDEX idx_blocked_users_blocked (blocked_id),
    INDEX idx_blocked_at (blocked_at),
    INDEX idx_blocker_blocked_active (blocker_id, blocked_id, is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 14. LANDLORD_PREFERENCES TABLE (V1, V13 relational tables)
-- ============================================================
CREATE TABLE IF NOT EXISTS landlord_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    property_id BIGINT,
    preferred_marital_status JSON NOT NULL,
    preferred_employment_type JSON NOT NULL,
    preferred_education_level JSON NOT NULL,
    min_income VARCHAR(50),
    rent_min INT,
    rent_max INT,
    age_min INT DEFAULT 18,
    age_max INT DEFAULT 99,
    require_verified BOOLEAN DEFAULT FALSE,
    require_social_profiles BOOLEAN DEFAULT FALSE,
    prefer_no_pets BOOLEAN DEFAULT FALSE,
    prefer_no_smoking BOOLEAN DEFAULT FALSE,
    match_weight_age INT DEFAULT 20,
    match_weight_income INT DEFAULT 25,
    match_weight_employment INT DEFAULT 15,
    match_weight_education INT DEFAULT 15,
    match_weight_verified INT DEFAULT 25,
    min_match_score INT DEFAULT 50,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_preference_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_preference_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL,
    INDEX idx_landlord_preferences_landlord (landlord_id),
    INDEX idx_landlord_preferences_property (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Relational preference tables (V13)
CREATE TABLE IF NOT EXISTS landlord_preference_marital_status (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    preference_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lpms_preference FOREIGN KEY (preference_id) REFERENCES landlord_preferences(id) ON DELETE CASCADE,
    UNIQUE KEY uk_preference_status (preference_id, status),
    INDEX idx_lpms_preference (preference_id),
    INDEX idx_lpms_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS landlord_preference_employment_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    preference_id BIGINT NOT NULL,
    employment_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lpet_preference FOREIGN KEY (preference_id) REFERENCES landlord_preferences(id) ON DELETE CASCADE,
    UNIQUE KEY uk_preference_employment (preference_id, employment_type),
    INDEX idx_lpet_preference (preference_id),
    INDEX idx_lpet_employment (employment_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS landlord_preference_education_level (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    preference_id BIGINT NOT NULL,
    education_level VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lpel_preference FOREIGN KEY (preference_id) REFERENCES landlord_preferences(id) ON DELETE CASCADE,
    UNIQUE KEY uk_preference_education (preference_id, education_level),
    INDEX idx_lpel_preference (preference_id),
    INDEX idx_lpel_education (education_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 15. PROPERTY_LOCATIONS TABLE (V2)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_location_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_location_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE,
    CONSTRAINT uk_property_location UNIQUE (property_id, location_id),
    INDEX idx_property_location_property (property_id),
    INDEX idx_property_location_location (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 16. TENANT_PREFERRED_LOCATIONS TABLE (V2)
-- ============================================================
CREATE TABLE IF NOT EXISTS tenant_preferred_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tenant_location_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_tenant_location_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE,
    CONSTRAINT uk_tenant_location UNIQUE (tenant_id, location_id),
    INDEX idx_tenant_location_tenant (tenant_id),
    INDEX idx_tenant_location_location (location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 17. NOTIFICATION_LOGS TABLE (V3, V7 FK, V14 FK constraints)
-- ============================================================
CREATE TABLE IF NOT EXISTS notification_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payload TEXT,
    whatsapp_message_id VARCHAR(100),
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_notification_logs_user (user_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 18. AUDIT_LOGS TABLE (V8)
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    action VARCHAR(50) NOT NULL,
    table_name VARCHAR(100) NOT NULL,
    record_id BIGINT,
    old_value JSON,
    new_value JSON,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_created_at (created_at),
    INDEX idx_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 19. LOGIN_ATTEMPTS TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS login_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT,
    email VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    user_agent TEXT,
    success BOOLEAN NOT NULL DEFAULT FALSE,
    failure_reason VARCHAR(100),
    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_login_attempts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_login_attempts_user (user_id),
    INDEX idx_login_attempts_email (email),
    INDEX idx_login_attempts_ip (ip_address),
    INDEX idx_login_attempts_time (attempted_at DESC),
    INDEX idx_login_attempts_success (success, attempted_at DESC),
    INDEX idx_login_attempts_brute_force (email, ip_address, success, attempted_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 20. NOTIFICATION_TEMPLATES TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS notification_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_key VARCHAR(100) NOT NULL,
    template_name VARCHAR(200) NOT NULL,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    channel VARCHAR(50) NOT NULL DEFAULT 'WHATSAPP',
    subject VARCHAR(255),
    body TEXT NOT NULL,
    variables JSON,
    is_active BOOLEAN DEFAULT TRUE,
    version INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_template_version (template_key, language, version),
    INDEX idx_notification_templates_key (template_key),
    INDEX idx_notification_templates_active (is_active, channel),
    INDEX idx_notification_templates_language (language),
    INDEX idx_notification_template_lookup (template_key, language, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed notification templates
INSERT IGNORE INTO notification_templates (template_key, template_name, language, channel, body, variables) VALUES
('MATCH_CREATED', 'Match Created Notification', 'en', 'WHATSAPP', 
 '🎉 Great news! You have a new match for {{property_title}}. Open HouseHunt to start chatting!', 
 '["property_title"]'),
('NEW_MESSAGE', 'New Message Notification', 'en', 'WHATSAPP',
 '💬 You have a new message from {{sender_name}} about {{property_title}}.',
 '["sender_name", "property_title"]'),
('APPLICATION_RECEIVED', 'Application Received', 'en', 'WHATSAPP',
 '📝 New application received for {{property_title}} from {{tenant_name}}.',
 '["property_title", "tenant_name"]'),
('MATCH_EXPIRING', 'Match Expiring Warning', 'en', 'WHATSAPP',
 '⏰ Your match for {{property_title}} expires in {{days_left}} days. Take action now!',
 '["property_title", "days_left"]');

-- ============================================================
-- 21. PROPERTY_REVIEWS TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_reviews (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    match_id BIGINT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    review_title VARCHAR(200),
    review_text TEXT,
    landlord_response TEXT,
    landlord_responded_at TIMESTAMP NULL,
    is_anonymous BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_property_tenant_review (property_id, tenant_id),
    INDEX idx_property_reviews_property (property_id, rating),
    INDEX idx_property_reviews_tenant (tenant_id),
    INDEX idx_property_reviews_rating (rating),
    INDEX idx_property_reviews_created (created_at),
    INDEX idx_property_reviews_listing (property_id, is_deleted, rating, created_at),
    CONSTRAINT fk_review_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 22. SAVED_SEARCHES TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS saved_searches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    search_name VARCHAR(200),
    search_criteria JSON NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    notify_new_matches BOOLEAN DEFAULT FALSE,
    last_notified_at TIMESTAMP NULL,
    last_alert_sent_at DATETIME NULL,
    result_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_saved_searches_tenant (tenant_id),
    INDEX idx_saved_searches_active (is_active, notify_new_matches),
    INDEX idx_saved_searches_notify (is_active, notify_new_matches, last_notified_at),
    CONSTRAINT fk_saved_search_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 23. PROPERTY_AMENITIES TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_amenities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    amenity_key VARCHAR(100) NOT NULL,
    amenity_value VARCHAR(255),
    is_highlighted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_property_amenity (property_id, amenity_key),
    INDEX idx_property_amenities_property (property_id),
    INDEX idx_property_amenities_key (amenity_key),
    INDEX idx_property_amenities_search (amenity_key, property_id),
    CONSTRAINT fk_amenity_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 24. AMENITY_TYPES TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS amenity_types (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    amenity_key VARCHAR(100) NOT NULL UNIQUE,
    amenity_name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL,
    icon VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_amenity_types_category (category),
    INDEX idx_amenity_types_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed standard amenities
INSERT IGNORE INTO amenity_types (amenity_key, amenity_name, category, icon, display_order) VALUES
('parking', 'Parking Space', 'BUILDING', 'car', 1),
('ac', 'Air Conditioning', 'INDOOR', 'snowflake', 2),
('furnished', 'Furnished', 'INDOOR', 'couch', 3),
('pet_friendly', 'Pet Friendly', 'POLICY', 'paw', 4),
('pool', 'Swimming Pool', 'OUTDOOR', 'water', 5),
('gym', 'Gym/Fitness Center', 'BUILDING', 'dumbbell', 6),
('security', '24/7 Security', 'SECURITY', 'shield', 7),
('elevator', 'Elevator', 'BUILDING', 'arrow-up', 8),
('laundry', 'Laundry Facility', 'BUILDING', 'shirt', 9),
('wifi', 'High-Speed WiFi', 'INDOOR', 'wifi', 10),
('balcony', 'Balcony', 'INDOOR', 'sun', 11),
('storage', 'Storage Space', 'INDOOR', 'box', 12),
('garden', 'Garden', 'OUTDOOR', 'leaf', 13),
('generator', 'Backup Generator', 'BUILDING', 'zap', 14),
('water_tank', 'Water Storage', 'BUILDING', 'droplet', 15);

-- ============================================================
-- 25. AGENTS TABLE (V22)
-- ============================================================
CREATE TABLE IF NOT EXISTS agents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    company_name VARCHAR(255),
    license_number VARCHAR(100),
    bio TEXT,
    profile_image_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    max_properties INT DEFAULT 10,
    max_appointments_per_day INT DEFAULT 8,
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_agent_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_agents_user (user_id),
    INDEX idx_agents_active (is_active),
    INDEX idx_agents_verified (is_verified),
    INDEX idx_agents_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 26. PROPERTY_AGENTS TABLE (V22)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_agents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    assigned_by BIGINT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    unassigned_at TIMESTAMP NULL,
    unassigned_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_agent_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_agent_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_agent_assigned_by FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_property_agent_unassigned_by FOREIGN KEY (unassigned_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT uk_property_agents_active UNIQUE (property_id, is_active),
    INDEX idx_property_agents_property (property_id),
    INDEX idx_property_agents_agent (agent_id),
    INDEX idx_property_agents_active (is_active),
    INDEX idx_property_agents_agent_active (agent_id, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 27. APPOINTMENTS TABLE (V22, V23 constraints)
-- ============================================================
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    match_id BIGINT NULL,
    appointment_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    tenant_notes TEXT,
    agent_notes TEXT,
    rescheduled_from BIGINT NULL,
    rescheduled_reason TEXT,
    confirmed_at TIMESTAMP NULL,
    cancelled_at TIMESTAMP NULL,
    cancellation_reason TEXT,
    completed_at TIMESTAMP NULL,
    no_show_at TIMESTAMP NULL,
    reminder_sent_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL,
    CONSTRAINT fk_appointment_rescheduled_from FOREIGN KEY (rescheduled_from) REFERENCES appointments(id) ON DELETE SET NULL,
    CONSTRAINT uk_appointment_agent_time_slot UNIQUE (agent_id, appointment_date, start_time),
    INDEX idx_appointments_tenant (tenant_id),
    INDEX idx_appointments_agent (agent_id),
    INDEX idx_appointments_property (property_id),
    INDEX idx_appointments_match (match_id),
    INDEX idx_appointments_status (status),
    INDEX idx_appointments_date (appointment_date),
    INDEX idx_appointments_agent_date (agent_id, appointment_date),
    INDEX idx_appointments_tenant_date (tenant_id, appointment_date),
    INDEX idx_appointments_agent_status (agent_id, status),
    INDEX idx_appointments_tenant_status (tenant_id, status),
    INDEX idx_appointments_agent_time_slot (agent_id, appointment_date, start_time, end_time),
    INDEX idx_appointments_agent_date_time (agent_id, appointment_date, start_time, end_time),
    INDEX idx_appointments_agent_date_status (agent_id, appointment_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 28. SUBSCRIPTIONS TABLE (V24)
-- ============================================================
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_type VARCHAR(50) NOT NULL DEFAULT 'FREE',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    start_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_date TIMESTAMP NULL,
    payment_reference VARCHAR(255),
    amount_paid DECIMAL(10, 2) DEFAULT 0.00,
    currency VARCHAR(10) DEFAULT 'USD',
    auto_renew BOOLEAN DEFAULT FALSE,
    cancelled_at TIMESTAMP NULL,
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_subscription_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_subscriptions_user (user_id),
    INDEX idx_subscriptions_status (status),
    INDEX idx_subscriptions_plan (plan_type),
    INDEX idx_subscriptions_end_date (end_date),
    INDEX idx_subscriptions_user_status (user_id, status),
    INDEX idx_subscriptions_active_check (user_id, status, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 29. SWIPE_TRACKING TABLE (V24)
-- ============================================================
CREATE TABLE IF NOT EXISTS swipe_tracking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    total_swipes INT DEFAULT 0,
    positive_swipes INT DEFAULT 0,
    negative_swipes INT DEFAULT 0,
    last_swipe_at TIMESTAMP NULL,
    last_reset_at TIMESTAMP NULL,
    free_swipes_used INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_swipe_tracking_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_swipe_tracking_user (user_id),
    INDEX idx_swipe_tracking_user (user_id),
    INDEX idx_swipe_tracking_positive (positive_swipes),
    INDEX idx_swipe_tracking_limit (user_id, free_swipes_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 30. SUBSCRIPTION_PLANS TABLE (V24)
-- ============================================================
CREATE TABLE IF NOT EXISTS subscription_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_code VARCHAR(50) NOT NULL UNIQUE,
    plan_name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    duration_days INT NOT NULL,
    max_swipes INT DEFAULT -1,
    features JSON,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plans_code (plan_code),
    INDEX idx_plans_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO subscription_plans (plan_code, plan_name, description, price, currency, duration_days, max_swipes, features) VALUES
('FREE', 'Free Plan', 'Basic access with limited swipes', 0.00, 'USD', 30, 7, '{"swipes": 7, "features": ["basic_matching"]}'),
('BASIC', 'Basic Plan', 'Unlimited swipes for 30 days', 9.99, 'USD', 30, -1, '{"swipes": -1, "features": ["unlimited_swipes", "priority_visibility"]}'),
('PREMIUM', 'Premium Plan', 'Unlimited swipes with premium features', 19.99, 'USD', 30, -1, '{"swipes": -1, "features": ["unlimited_swipes", "priority_visibility", "advanced_filters", "read_receipts"]}');

-- ============================================================
-- 31. SYSTEM_CONFIG TABLE (V16, V26b)
-- ============================================================
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    updated_by BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_system_config_key (config_key),
    INDEX idx_system_config_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO system_config (config_key, config_value, description) VALUES
('re_swipe_allowed_after_hours', '24', 'Hours before a user can re-swipe on the same property/tenant combination'),
('query.timeout.ms', '5000', 'Default query timeout in milliseconds'),
('query.timeout.critical.ms', '10000', 'Critical path query timeout in milliseconds'),
('swipe.queue.batch.size', '50', 'Number of tenants to load in swipe queue'),
('match.expiration.days', '30', 'Days before match expires'),
('max.matches.per.property', '10', 'Maximum active matches per property'),
('performance.slow_query_threshold_ms', '1000', 'Threshold in ms to log slow queries'),
('performance.enable_query_logging', 'true', 'Enable/disable query performance logging'),
('performance.log_sample_rate', '0.1', 'Sample rate for query logging (0.1 = 10%)');

-- ============================================================
-- 32. SWIPE_QUEUE_CACHE TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS swipe_queue_cache (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    tenant_first_name VARCHAR(100),
    tenant_last_name VARCHAR(100),
    tenant_phone VARCHAR(20),
    tenant_date_of_birth DATE,
    tenant_gender VARCHAR(50),
    tenant_marital_status VARCHAR(50),
    tenant_employment_type VARCHAR(50),
    tenant_employer_name VARCHAR(255),
    tenant_income_range VARCHAR(50),
    tenant_education_level VARCHAR(50),
    tenant_is_verified BOOLEAN,
    tenant_profile_image_url VARCHAR(500),
    tenant_bio TEXT,
    social_profile_count INT DEFAULT 0,
    preferred_location_ids JSON,
    has_applied BOOLEAN DEFAULT FALSE,
    last_refreshed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY idx_swipe_queue_tenant (tenant_id),
    INDEX idx_swipe_queue_verified (tenant_is_verified),
    INDEX idx_swipe_queue_refreshed (last_refreshed_at),
    INDEX idx_swipe_queue_filter (tenant_is_verified, tenant_marital_status, tenant_employment_type, tenant_income_range)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 33. QUERY_PERFORMANCE_LOG TABLE (V14)
-- ============================================================
CREATE TABLE IF NOT EXISTS query_performance_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    query_name VARCHAR(200) NOT NULL,
    query_hash VARCHAR(64),
    execution_time_ms INT NOT NULL,
    rows_affected INT,
    query_params JSON,
    user_id BIGINT NULL,
    session_id VARCHAR(100),
    executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_query_perf_name (query_name, executed_at DESC),
    INDEX idx_query_perf_slow (execution_time_ms DESC, executed_at DESC),
    INDEX idx_query_perf_time (executed_at DESC),
    INDEX idx_query_perf_user (user_id, executed_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 34. TENANT_RESPONSE_TIMES TABLE (V21)
-- ============================================================
CREATE TABLE IF NOT EXISTS tenant_response_times (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    message_id BIGINT NOT NULL,
    response_time_hours DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenant_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
    INDEX idx_response_times_tenant (tenant_id),
    INDEX idx_response_times_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 35. TENANT_VERIFICATION_DOCUMENTS TABLE (V10)
-- ============================================================
CREATE TABLE IF NOT EXISTS tenant_verification_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    document_url VARCHAR(500) NOT NULL,
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    verified_by BIGINT NULL,
    verified_at TIMESTAMP NULL,
    rejection_reason TEXT,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_verification_tenant FOREIGN KEY (tenant_id) REFERENCES tenant_profiles(id) ON DELETE CASCADE,
    INDEX idx_verification_tenant (tenant_id),
    INDEX idx_verification_status (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 36. USER_NOTIFICATION_PREFERENCES TABLE (V26b)
-- ============================================================
CREATE TABLE IF NOT EXISTS user_notification_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    email_notifications BOOLEAN DEFAULT TRUE,
    push_notifications BOOLEAN DEFAULT TRUE,
    whatsapp_notifications BOOLEAN DEFAULT TRUE,
    new_match_notification BOOLEAN DEFAULT TRUE,
    new_message_notification BOOLEAN DEFAULT TRUE,
    application_status_notification BOOLEAN DEFAULT TRUE,
    marketing_notifications BOOLEAN DEFAULT FALSE,
    quiet_hours_start TIME NULL,
    quiet_hours_end TIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_unp_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_unp_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 37. APPLICATION_STATUS_HISTORY TABLE (V26b)
-- ============================================================
CREATE TABLE IF NOT EXISTS application_status_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_by BIGINT,
    change_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ash_application FOREIGN KEY (application_id) REFERENCES property_applications(id) ON DELETE CASCADE,
    CONSTRAINT fk_ash_changed_by FOREIGN KEY (changed_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_ash_application (application_id),
    INDEX idx_ash_created (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 38. PROPERTY_ALERTS TABLE (V26a, V28)
-- ============================================================
CREATE TABLE IF NOT EXISTS property_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    alert_type VARCHAR(50) NOT NULL DEFAULT 'NEW_PROPERTY',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    is_sent BOOLEAN NOT NULL DEFAULT FALSE,
    sent_at DATETIME NULL,
    read_at DATETIME NULL,
    notified_via VARCHAR(100) DEFAULT 'IN_APP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    INDEX idx_alerts_tenant_unread (tenant_id, is_read, created_at DESC),
    INDEX idx_alerts_property (property_id),
    INDEX idx_alerts_sent (is_sent, sent_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 39. USER_SESSIONS TABLE (V10)
-- ============================================================
CREATE TABLE IF NOT EXISTS user_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    session_token VARCHAR(255) NOT NULL,
    device_info TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_sessions_user (user_id),
    INDEX idx_user_sessions_token (session_token),
    INDEX idx_user_sessions_active (is_active, expires_at),
    INDEX idx_sessions_cleanup (is_active, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 40. NOTIFICATION_PREFERENCES TABLE (V10)
-- ============================================================
CREATE TABLE IF NOT EXISTS notification_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    whatsapp_enabled BOOLEAN DEFAULT TRUE,
    whatsapp_match_notifications BOOLEAN DEFAULT TRUE,
    whatsapp_message_notifications BOOLEAN DEFAULT TRUE,
    whatsapp_application_notifications BOOLEAN DEFAULT TRUE,
    whatsapp_marketing BOOLEAN DEFAULT FALSE,
    email_enabled BOOLEAN DEFAULT TRUE,
    email_match_notifications BOOLEAN DEFAULT TRUE,
    email_message_notifications BOOLEAN DEFAULT FALSE,
    email_weekly_digest BOOLEAN DEFAULT TRUE,
    push_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_pref_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notification_prefs_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 41. TENANT_PROFILE_SUMMARY TABLE (V16)
-- ============================================================
CREATE TABLE IF NOT EXISTS tenant_profile_summary (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    phone VARCHAR(20),
    date_of_birth DATE,
    gender VARCHAR(50),
    marital_status VARCHAR(50),
    employment_type VARCHAR(50),
    employer_name VARCHAR(255),
    income_range VARCHAR(50),
    education_level VARCHAR(50),
    is_verified BOOLEAN,
    profile_image_url VARCHAR(500),
    bio TEXT,
    is_deleted BOOLEAN DEFAULT FALSE,
    last_refreshed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tps_tenant (tenant_id),
    INDEX idx_tps_filter (marital_status, employment_type, education_level, income_range, is_verified),
    INDEX idx_tps_verified (is_verified),
    INDEX idx_tps_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 41b. DEFERRED FOREIGN KEY CONSTRAINTS
-- Resolving circular dependencies between tables
-- ============================================================

-- FK for property_applications -> swipe_matches (created after both tables exist)
ALTER TABLE property_applications 
    ADD CONSTRAINT fk_application_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL;

-- FK for conversations -> swipe_matches (created after both tables exist)
ALTER TABLE conversations 
    ADD CONSTRAINT fk_conversation_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE CASCADE;

-- FK for conversations -> agents (created after agents table exists)
ALTER TABLE conversations 
    ADD CONSTRAINT fk_conversation_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE SET NULL;

-- FK for swipe_matches -> conversations (created after both tables exist)
ALTER TABLE swipe_matches 
    ADD CONSTRAINT fk_swipe_matches_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE SET NULL;

-- ============================================================
-- 42. VIEWS
-- ============================================================

-- View for active matches with property details
CREATE OR REPLACE VIEW v_active_matches AS
SELECT 
    sm.id AS match_id,
    sm.property_id,
    p.title AS property_title,
    p.rent_amount,
    p.address_line1,
    p.city,
    sm.landlord_id,
    CONCAT(lp.first_name, ' ', lp.last_name) AS landlord_name,
    sm.tenant_id,
    CONCAT(tp.first_name, ' ', tp.last_name) AS tenant_name,
    tp.phone AS tenant_phone,
    sm.created_at AS matched_at,
    sm.expires_at,
    c.id AS conversation_id
FROM swipe_matches sm
JOIN properties p ON sm.property_id = p.id
JOIN users u_landlord ON sm.landlord_id = u_landlord.id
JOIN landlord_profiles lp ON u_landlord.id = lp.user_id
JOIN users u_tenant ON sm.tenant_id = u_tenant.id
JOIN tenant_profiles tp ON u_tenant.id = tp.user_id
LEFT JOIN conversations c ON sm.id = c.match_id
WHERE sm.match_status = 'ACTIVE'
AND (sm.expires_at IS NULL OR sm.expires_at > NOW());

-- View for landlord dashboard stats
CREATE OR REPLACE VIEW v_landlord_stats AS
SELECT 
    lp.user_id AS landlord_id,
    COUNT(DISTINCT p.id) AS total_properties,
    COUNT(DISTINCT CASE WHEN p.is_available = TRUE THEN p.id END) AS available_properties,
    COUNT(DISTINCT pa.id) AS total_applications,
    COUNT(DISTINCT CASE WHEN pa.status = 'APPLIED' THEN pa.id END) AS pending_applications,
    COUNT(DISTINCT sm.id) AS total_matches,
    COUNT(DISTINCT CASE WHEN sm.match_status = 'ACTIVE' THEN sm.id END) AS active_matches
FROM landlord_profiles lp
LEFT JOIN properties p ON lp.user_id = p.landlord_id AND p.is_deleted = FALSE
LEFT JOIN property_applications pa ON p.id = pa.property_id AND pa.is_deleted = FALSE
LEFT JOIN swipe_matches sm ON lp.user_id = sm.landlord_id
GROUP BY lp.user_id;

-- View for property average ratings
CREATE OR REPLACE VIEW v_property_ratings AS
SELECT 
    p.id AS property_id,
    p.title AS property_title,
    COUNT(pr.id) AS review_count,
    AVG(pr.rating) AS average_rating,
    MAX(pr.created_at) AS last_review_at
FROM properties p
LEFT JOIN property_reviews pr ON p.id = pr.property_id AND pr.is_deleted = FALSE
WHERE p.is_deleted = FALSE
GROUP BY p.id, p.title;

-- View for unread message counts
CREATE OR REPLACE VIEW v_unread_messages AS
SELECT 
    c.id AS conversation_id,
    c.user1_id,
    c.user2_id,
    COUNT(CASE WHEN m.is_read = FALSE AND m.sender_id != c.user1_id THEN 1 END) AS unread_for_user1,
    COUNT(CASE WHEN m.is_read = FALSE AND m.sender_id != c.user2_id THEN 1 END) AS unread_for_user2,
    MAX(m.created_at) AS last_message_at
FROM conversations c
LEFT JOIN messages m ON c.id = m.conversation_id
GROUP BY c.id, c.user1_id, c.user2_id;

-- View for login attempt statistics
CREATE OR REPLACE VIEW v_login_attempts_stats AS
SELECT 
    DATE(attempted_at) AS attempt_date,
    COUNT(*) AS total_attempts,
    SUM(CASE WHEN success = TRUE THEN 1 ELSE 0 END) AS successful_logins,
    SUM(CASE WHEN success = FALSE THEN 1 ELSE 0 END) AS failed_attempts,
    COUNT(DISTINCT ip_address) AS unique_ips,
    COUNT(DISTINCT email) AS unique_emails
FROM login_attempts
WHERE attempted_at >= DATE_SUB(NOW(), INTERVAL 30 DAY)
GROUP BY DATE(attempted_at);

-- View for appointment conflicts
CREATE OR REPLACE VIEW v_appointment_conflicts AS
SELECT
    a1.id AS appointment_id_1,
    a2.id AS appointment_id_2,
    a1.agent_id,
    a1.appointment_date,
    a1.start_time AS slot1_start,
    a1.end_time AS slot1_end,
    a2.start_time AS slot2_start,
    a2.end_time AS slot2_end
FROM appointments a1
JOIN appointments a2 ON a1.agent_id = a2.agent_id
    AND a1.appointment_date = a2.appointment_date
    AND a1.id != a2.id
    AND a1.status NOT IN ('CANCELLED', 'NO_SHOW')
    AND a2.status NOT IN ('CANCELLED', 'NO_SHOW')
WHERE (
    (a1.start_time < a2.end_time AND a1.end_time > a2.start_time)
);

-- View for agent daily schedule
CREATE OR REPLACE VIEW v_agent_daily_schedule AS
SELECT
    a.agent_id,
    a.appointment_date,
    COUNT(*) AS total_appointments,
    SUM(CASE WHEN a.status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN a.status = 'CONFIRMED' THEN 1 ELSE 0 END) AS confirmed_count,
    SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count,
    SUM(CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_count,
    MIN(a.start_time) AS earliest_slot,
    MAX(a.end_time) AS latest_slot
FROM appointments a
WHERE a.status NOT IN ('CANCELLED', 'NO_SHOW')
GROUP BY a.agent_id, a.appointment_date;

-- View for agent capacity checking
CREATE OR REPLACE VIEW v_agent_capacity AS
SELECT 
    a.id as agent_id,
    a.max_appointments_per_day,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status NOT IN ('CANCELLED', 'NO_SHOW') THEN 1 ELSE 0 END) as today_count,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status = 'PENDING' THEN 1 ELSE 0 END) as today_pending,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status = 'CONFIRMED' THEN 1 ELSE 0 END) as today_confirmed
FROM agents a
LEFT JOIN appointments apt ON a.id = apt.agent_id
WHERE a.is_active = TRUE AND a.is_deleted = FALSE
GROUP BY a.id, a.max_appointments_per_day;

-- View for tenant appointment counts
CREATE OR REPLACE VIEW v_tenant_appointment_counts AS
SELECT 
    tenant_id,
    SUM(CASE WHEN appointment_date = CURRENT_DATE THEN 1 ELSE 0 END) as today_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN appointment_date >= DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY) THEN 1 ELSE 0 END) as week_count
FROM appointments
WHERE status NOT IN ('CANCELLED')
GROUP BY tenant_id;

-- ============================================================
-- 43. STORED PROCEDURES
-- ============================================================

-- Stored procedure to refresh tenant summary cache
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_refresh_tenant_summary()
BEGIN
    REPLACE INTO tenant_profile_summary (
        tenant_id, first_name, last_name, phone, date_of_birth,
        gender, marital_status, employment_type, employer_name,
        income_range, education_level, is_verified, profile_image_url,
        bio, is_deleted, last_refreshed_at
    )
    SELECT 
        tp.user_id,
        tp.first_name,
        tp.last_name,
        tp.phone,
        tp.date_of_birth,
        tp.gender,
        tp.marital_status,
        tp.employment_type,
        tp.employer_name,
        tp.income_range,
        tp.education_level,
        tp.is_verified,
        tp.profile_image_url,
        tp.bio,
        tp.is_deleted,
        CURRENT_TIMESTAMP
    FROM tenant_profiles tp
    WHERE tp.is_deleted = FALSE;
END$$

-- Procedure to check brute force attempts
CREATE PROCEDURE IF NOT EXISTS sp_check_brute_force(
    IN p_email VARCHAR(255),
    IN p_ip_address VARCHAR(45),
    OUT p_is_locked BOOLEAN,
    OUT p_remaining_attempts INT
)
BEGIN
    DECLARE v_failed_attempts INT;
    DECLARE v_lockout_threshold INT DEFAULT 5;
    DECLARE v_lockout_window_minutes INT DEFAULT 15;
    
    SELECT COUNT(*) INTO v_failed_attempts
    FROM login_attempts
    WHERE (email = p_email OR ip_address = p_ip_address)
    AND success = FALSE
    AND attempted_at >= DATE_SUB(NOW(), INTERVAL v_lockout_window_minutes MINUTE);
    
    IF v_failed_attempts >= v_lockout_threshold THEN
        SET p_is_locked = TRUE;
        SET p_remaining_attempts = 0;
    ELSE
        SET p_is_locked = FALSE;
        SET p_remaining_attempts = v_lockout_threshold - v_failed_attempts;
    END IF;
END$$

-- Procedure to refresh swipe queue cache
CREATE PROCEDURE IF NOT EXISTS sp_refresh_swipe_queue(
    IN p_landlord_id BIGINT,
    IN p_property_id BIGINT
)
BEGIN
    INSERT INTO swipe_queue_cache (
        tenant_id, tenant_first_name, tenant_last_name, tenant_phone,
        tenant_date_of_birth, tenant_gender, tenant_marital_status,
        tenant_employment_type, tenant_employer_name, tenant_income_range,
        tenant_education_level, tenant_is_verified, tenant_profile_image_url,
        tenant_bio, social_profile_count, preferred_location_ids, has_applied
    )
    SELECT 
        u.id AS tenant_id,
        tp.first_name,
        tp.last_name,
        tp.phone,
        tp.date_of_birth,
        tp.gender,
        tp.marital_status,
        tp.employment_type,
        tp.employer_name,
        tp.income_range,
        tp.education_level,
        tp.is_verified,
        tp.profile_image_url,
        tp.bio,
        (SELECT COUNT(*) FROM social_profiles sp WHERE sp.user_id = u.id) AS social_profile_count,
        (SELECT JSON_ARRAYAGG(tpl.location_id) FROM tenant_preferred_locations tpl WHERE tpl.tenant_id = u.id) AS preferred_location_ids,
        EXISTS(
            SELECT 1 FROM property_applications pa 
            WHERE pa.property_id = p_property_id 
            AND pa.tenant_id = u.id 
            AND pa.is_deleted = FALSE
        ) AS has_applied
    FROM users u
    JOIN tenant_profiles tp ON u.id = tp.user_id
    WHERE u.role = 'TENANT'
    AND u.is_active = TRUE
    AND u.is_deleted = FALSE
    AND tp.is_deleted = FALSE
    AND NOT EXISTS (
        SELECT 1 FROM blocked_users bu
        WHERE (bu.blocker_id = p_landlord_id AND bu.blocked_id = u.id)
           OR (bu.blocker_id = u.id AND bu.blocked_id = p_landlord_id)
    )
    ON DUPLICATE KEY UPDATE
        tenant_first_name = VALUES(tenant_first_name),
        tenant_last_name = VALUES(tenant_last_name),
        last_refreshed_at = CURRENT_TIMESTAMP;
END$$

-- Trigger for updating conversation last_message_at
CREATE TRIGGER IF NOT EXISTS trg_update_conversation_last_message
AFTER INSERT ON messages
FOR EACH ROW
BEGIN
    UPDATE conversations
    SET last_message_at = NEW.created_at,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.conversation_id;
END$$

-- Trigger for swipe_actions audit
DROP TRIGGER IF EXISTS trg_swipe_actions_audit$$
CREATE TRIGGER trg_swipe_actions_audit
AFTER UPDATE ON swipe_actions
FOR EACH ROW
BEGIN
    IF OLD.is_deleted = FALSE AND NEW.is_deleted = TRUE THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, created_at)
        VALUES (NEW.landlord_id, 'SOFT_DELETE', 'swipe_actions', NEW.id, 
                JSON_OBJECT('is_deleted', OLD.is_deleted),
                JSON_OBJECT('is_deleted', NEW.is_deleted, 'deleted_at', NEW.deleted_at),
                NOW());
    END IF;
END$$

-- Trigger for match status changes
DROP TRIGGER IF EXISTS trg_swipe_matches_audit$$
CREATE TRIGGER trg_swipe_matches_audit
AFTER UPDATE ON swipe_matches
FOR EACH ROW
BEGIN
    IF OLD.match_status != NEW.match_status THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, created_at)
        VALUES (NEW.landlord_id, 'STATUS_CHANGE', 'swipe_matches', NEW.id,
                JSON_OBJECT('match_status', OLD.match_status),
                JSON_OBJECT('match_status', NEW.match_status, 'expired_at', NEW.expired_at),
                NOW());
    END IF;
END$$

-- Trigger for updating updated_at timestamps
DROP TRIGGER IF EXISTS update_tenant_profiles_timestamp$$
CREATE TRIGGER update_tenant_profiles_timestamp
BEFORE UPDATE ON tenant_profiles
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END$$

DROP TRIGGER IF EXISTS update_landlord_preferences_timestamp$$
CREATE TRIGGER update_landlord_preferences_timestamp
BEFORE UPDATE ON landlord_preferences
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END$$

DROP TRIGGER IF EXISTS update_properties_timestamp$$
CREATE TRIGGER update_properties_timestamp
BEFORE UPDATE ON properties
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END$$

-- Trigger for login attempts audit
DROP TRIGGER IF EXISTS trg_login_attempts_audit$$
CREATE TRIGGER trg_login_attempts_audit
AFTER INSERT ON login_attempts
FOR EACH ROW
BEGIN
    IF NEW.success = FALSE THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, new_value, ip_address, created_at)
        VALUES (NEW.user_id, 'LOGIN_FAILED', 'login_attempts', NEW.id,
                JSON_OBJECT('email', NEW.email, 'ip_address', NEW.ip_address, 'failure_reason', NEW.failure_reason),
                NEW.ip_address, NOW());
    END IF;
END$$

DELIMITER ;

-- ============================================================
-- 44. LOCATION SEED DATA
-- ============================================================
INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('Lagos', 'Lagos', 'Lagos', 'Nigeria', NULL),
('Abuja', 'Abuja', 'FCT', 'Nigeria', NULL),
('Ibadan', 'Ibadan', 'Oyo', 'Nigeria', NULL),
('Port Harcourt', 'Port Harcourt', 'Rivers', 'Nigeria', NULL),
('Benin City', 'Benin City', 'Edo', 'Nigeria', NULL);

SET @lagos_id = (SELECT id FROM locations WHERE name = 'Lagos' AND city = 'Lagos' LIMIT 1);

INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('Lekki', 'Lekki', 'Lagos', 'Nigeria', @lagos_id),
('Ikoyi', 'Ikoyi', 'Lagos', 'Nigeria', @lagos_id),
('Victoria Island', 'Victoria Island', 'Lagos', 'Nigeria', @lagos_id),
('Yaba', 'Yaba', 'Lagos', 'Nigeria', @lagos_id),
('Ikeja', 'Ikeja', 'Lagos', 'Nigeria', @lagos_id),
('Surulere', 'Surulere', 'Lagos', 'Nigeria', @lagos_id),
('Apapa', 'Apapa', 'Lagos', 'Nigeria', @lagos_id),
('Ojuelegba', 'Ojuelegba', 'Lagos', 'Nigeria', @lagos_id),
('Mushin', 'Mushin', 'Lagos', 'Nigeria', @lagos_id),
('Oshodi', 'Oshodi', 'Lagos', 'Nigeria', @lagos_id);

SET @lekki_id = (SELECT id FROM locations WHERE name = 'Lekki' AND city = 'Lekki' LIMIT 1);

INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('Lekki Phase 1', 'Lekki', 'Lagos', 'Nigeria', @lekki_id),
('Lekki Phase 2', 'Lekki', 'Lagos', 'Nigeria', @lekki_id),
('Lekki Peninsula', 'Lekki', 'Lagos', 'Nigeria', @lekki_id);

SET @abuja_id = (SELECT id FROM locations WHERE name = 'Abuja' AND city = 'Abuja' LIMIT 1);

INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('Gwagwalada', 'Gwagwalada', 'FCT', 'Nigeria', @abuja_id),
('Kuje', 'Kuje', 'FCT', 'Nigeria', @abuja_id),
('Bwari', 'Bwari', 'FCT', 'Nigeria', @abuja_id),
('Asokoro', 'Asokoro', 'FCT', 'Nigeria', @abuja_id),
('Maitama', 'Maitama', 'FCT', 'Nigeria', @abuja_id),
('Wuse 2', 'Wuse 2', 'FCT', 'Nigeria', @abuja_id);

SET @ibadan_id = (SELECT id FROM locations WHERE name = 'Ibadan' AND city = 'Ibadan' LIMIT 1);

INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('Bodija', 'Bodija', 'Oyo', 'Nigeria', @ibadan_id),
('Iwo Road', 'Iwo Road', 'Oyo', 'Nigeria', @ibadan_id),
('Dugbe', 'Dugbe', 'Oyo', 'Nigeria', @ibadan_id),
('Ring Road', 'Ring Road', 'Oyo', 'Nigeria', @ibadan_id);

SET @ph_id = (SELECT id FROM locations WHERE name = 'Port Harcourt' AND city = 'Port Harcourt' LIMIT 1);

INSERT IGNORE INTO locations (name, city, state, country, parent_id) VALUES 
('GRA', 'GRA', 'Rivers', 'Nigeria', @ph_id),
('D-Line', 'D-Line', 'Rivers', 'Nigeria', @ph_id),
('Oil Mill', 'Oil Mill', 'Rivers', 'Nigeria', @ph_id),
('Trans Amadi', 'Trans Amadi', 'Rivers', 'Nigeria', @ph_id);

-- ============================================================
-- 45. SEED DEFAULT LANDLORD USERS
-- ============================================================
INSERT IGNORE INTO users (email, password_hash, role, is_active, whatsapp_opt_in, whatsapp_opt_out, property_alerts_enabled, token_version) VALUES
('admin@househunt.ng', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqX3KJhG5qQ5qQ5qQ5qQ5qQ5qQ5qQ5q', 'ADMIN', TRUE, FALSE, FALSE, TRUE, 0),
('landlord1@househunt.ng', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqX3KJhG5qQ5qQ5qQ5qQ5qQ5qQ5qQ5q', 'LANDLORD', TRUE, FALSE, FALSE, TRUE, 0),
('tenant1@househunt.ng', '$2a$10$N9qo8uLOickgx2ZMRZoMy.MrqX3KJhG5qQ5qQ5qQ5qQ5qQ5qQ5qQ5q', 'TENANT', TRUE, FALSE, FALSE, TRUE, 0);

-- Insert landlord profile for landlord1
SET @landlord1_id = (SELECT id FROM users WHERE email = 'landlord1@househunt.ng' LIMIT 1);
INSERT IGNORE INTO landlord_profiles (user_id, first_name, last_name, company_name, is_verified, kyc_status) VALUES
(@landlord1_id, 'John', 'Smith', 'Smith Properties Ltd', TRUE, 'APPROVED');

-- Insert tenant profile for tenant1
SET @tenant1_id = (SELECT id FROM users WHERE email = 'tenant1@househunt.ng' LIMIT 1);
INSERT IGNORE INTO tenant_profiles (user_id, first_name, last_name, gender, marital_status, employment_type, income_range, education_level) VALUES
(@tenant1_id, 'Jane', 'Doe', 'FEMALE', 'SINGLE', 'EMPLOYED', 'N500K-1M', 'BACHELORS');

-- ============================================================
-- 46. END OF RECONSTRUCTION
-- ============================================================
-- Verify all tables were created
SELECT TABLE_NAME, TABLE_ROWS 
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'househunta' 
ORDER BY TABLE_NAME;
