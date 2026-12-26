-- ============================================================
-- BASE TABLES - Core schema for HouseHunt platform
-- This migration MUST run before all other migrations (V2-V8)
-- ============================================================

-- ==================== USERS TABLE ====================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'TENANT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    whatsapp_number VARCHAR(20),
    whatsapp_opt_in BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (is_active),
    INDEX idx_users_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== LANDLORD_PROFILES TABLE ====================
CREATE TABLE IF NOT EXISTS landlord_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    company_name VARCHAR(255),
    business_registration VARCHAR(100),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_status VARCHAR(50) DEFAULT 'PENDING',
    kyc_document_url VARCHAR(500),
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_landlord_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_landlord_profiles_user (user_id),
    INDEX idx_landlord_profiles_verified (is_verified),
    INDEX idx_landlord_profiles_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== TENANT_PROFILES TABLE ====================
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
    education_level VARCHAR(50) NOT NULL,
    rental_history_years INT DEFAULT 0,
    previous_landlord_contact VARCHAR(255),
    has_eviction_history BOOLEAN DEFAULT FALSE,
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    kyc_document_url VARCHAR(500),
    kyc_status VARCHAR(50) DEFAULT 'PENDING',
    profile_completeness_score INT DEFAULT 0,
    bio TEXT,
    profile_image_url VARCHAR(500),
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tenant_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_tenant_profiles_user (user_id),
    INDEX idx_tenant_profiles_gender (gender),
    INDEX idx_tenant_profiles_marital_status (marital_status),
    INDEX idx_tenant_profiles_employment_type (employment_type),
    INDEX idx_tenant_profiles_income_range (income_range),
    INDEX idx_tenant_profiles_education_level (education_level),
    INDEX idx_tenant_profiles_verified (is_verified),
    INDEX idx_tenant_profiles_kyc (kyc_status),
    INDEX idx_tenant_profiles_deleted (is_deleted),
    INDEX idx_tenant_profiles_filter_primary (marital_status, employment_type, education_level, income_range, is_verified),
    INDEX idx_tenant_profiles_age (date_of_birth),
    INDEX idx_tenant_profiles_income (income_range)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== PROPERTIES TABLE ====================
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
    available_from DATE,
    listing_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    application_deadline DATE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_properties_landlord (landlord_id),
    INDEX idx_properties_city (city),
    INDEX idx_properties_state (state),
    INDEX idx_properties_type (property_type),
    INDEX idx_properties_status (listing_status),
    INDEX idx_properties_available (is_available),
    INDEX idx_properties_rent (rent_amount),
    INDEX idx_properties_deleted (is_deleted),
    INDEX idx_properties_landlord_status (landlord_id, is_available, listing_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SOCIAL_PROFILES TABLE ====================
CREATE TABLE IF NOT EXISTS social_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    platform VARCHAR(50) NOT NULL,
    profile_url VARCHAR(500) NOT NULL,
    is_verified BOOLEAN DEFAULT FALSE,
    verified_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_social_profile_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_social_profiles_user (user_id),
    INDEX idx_social_profiles_platform (platform)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== CONVERSATIONS TABLE ====================
CREATE TABLE IF NOT EXISTS conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_conversation_user1 FOREIGN KEY (user1_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_conversation_user2 FOREIGN KEY (user2_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_conversations_user1 (user1_id),
    INDEX idx_conversations_user2 (user2_id),
    INDEX idx_conversations_users (user1_id, user2_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== MESSAGES TABLE ====================
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_message_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_message_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_conversation (conversation_id),
    INDEX idx_messages_sender (sender_id),
    INDEX idx_messages_created_at (created_at DESC),
    INDEX idx_messages_conversation_read (conversation_id, is_read),
    INDEX idx_messages_conversation_time (conversation_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SWIPE_ACTIONS TABLE ====================
CREATE TABLE IF NOT EXISTS swipe_actions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    swipe_direction VARCHAR(50) NOT NULL,
    swipe_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_swipe_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_swipe_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_swipe_actions_unique UNIQUE (property_id, landlord_id, tenant_id, swipe_direction),
    INDEX idx_swipe_actions_landlord (landlord_id),
    INDEX idx_swipe_actions_tenant (tenant_id),
    INDEX idx_swipe_actions_property (property_id),
    INDEX idx_swipe_actions_landlord_property (landlord_id, property_id),
    INDEX idx_swipe_actions_direction (swipe_direction),
    INDEX idx_swipe_actions_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SWIPE_MATCHES TABLE ====================
CREATE TABLE IF NOT EXISTS swipe_matches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    match_status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_match_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_swipe_matches_property (property_id),
    INDEX idx_swipe_matches_landlord (landlord_id),
    INDEX idx_swipe_matches_tenant (tenant_id),
    INDEX idx_swipe_matches_status (match_status),
    INDEX idx_swipe_matches_landlord_tenant (landlord_id, tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== LANDLORD_PREFERENCES TABLE ====================
CREATE TABLE IF NOT EXISTS landlord_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    property_id BIGINT,
    preferred_marital_status JSON NOT NULL,
    preferred_employment_type JSON NOT NULL,
    preferred_education_level JSON NOT NULL,
    min_income VARCHAR(50),
    age_min INT DEFAULT 18,
    age_max INT DEFAULT 99,
    require_verified BOOLEAN DEFAULT FALSE,
    require_social_profiles BOOLEAN DEFAULT FALSE,
    prefer_no_pets BOOLEAN DEFAULT FALSE,
    prefer_no_smoking BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_preference_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_preference_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE SET NULL,
    INDEX idx_landlord_preferences_landlord (landlord_id),
    INDEX idx_landlord_preferences_property (property_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
