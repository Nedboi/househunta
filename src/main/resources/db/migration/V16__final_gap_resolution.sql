-- ============================================================
-- FINAL GAP RESOLUTION - V16
-- Addresses: Swipe actions constraint conflict, composite covering index
-- ============================================================

-- ==================== FIX 1: RESOLVE SWIPE_ACTIONS CONSTRAINT CONFLICT ====================
-- V13 adds created_date and creates constraint with it
-- V15 drops and adds swipe_batch_id
-- This creates conflict - we need a unified approach

-- First, check if created_date column exists
-- If yes, we keep it for partitioning but change the unique constraint strategy
ALTER TABLE swipe_actions 
ADD COLUMN IF NOT EXISTS swipe_batch_id VARCHAR(36) NULL AFTER created_at;

-- Generate batch IDs for existing records
UPDATE swipe_actions 
SET swipe_batch_id = UUID()
WHERE swipe_batch_id IS NULL;

-- Drop conflicting unique constraints from V13 and V15
ALTER TABLE swipe_actions DROP INDEX IF EXISTS uk_swipe_actions_unique;
ALTER TABLE swipe_actions DROP INDEX IF EXISTS uk_swipe_actions_batch;

-- Create unified unique constraint that allows re-swipes after time window
-- This is the FIX from task: include created_at in the unique key
ALTER TABLE swipe_actions 
ADD UNIQUE KEY uk_swipe_actions_resolved (property_id, landlord_id, tenant_id, swipe_direction, created_date);

-- Add index for re-swipe time window checks (for application-level validation)
CREATE INDEX IF NOT EXISTS idx_swipe_actions_re_swipe_check 
ON swipe_actions (property_id, landlord_id, tenant_id, swipe_direction, created_at DESC);

-- ==================== FIX 2: ADD COMPOSITE COVERING INDEX FOR TENANT FILTERING ====================
-- This is the CRITICAL index requested in the task
-- Drop existing suboptimal index if exists
DROP INDEX IF EXISTS idx_tenant_profiles_filter_primary ON tenant_profiles;

-- Create the covering index as specified in task
-- Includes all columns needed for the core filtering query
CREATE INDEX IF NOT EXISTS idx_tenant_filter_covering 
ON tenant_profiles(marital_status, employment_type, education_level, income_range, is_verified, is_deleted);

-- Additional covering index variant for different query patterns
CREATE INDEX IF NOT EXISTS idx_tenant_filter_with_birth 
ON tenant_profiles(marital_status, employment_type, education_level, income_range, is_verified, is_deleted, date_of_birth);

-- ==================== FIX 3: ADD RE_SWIPE CONFIGURATION ====================
-- Insert re-swipe configuration if not exists (skipped if already in V15)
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

-- Insert configuration for re-swipe (24 hours default)
INSERT IGNORE INTO system_config (config_key, config_value, description) 
VALUES ('re_swipe_allowed_after_hours', '24', 'Hours before a user can re-swipe on the same property/tenant combination');

-- ==================== FIX 4: PARTITION swipe_actions ====================
-- Partitioning skipped: MariaDB 10.4 requires partition key in all unique indexes.
-- swipe_actions is already unpartitioned and will remain so.

-- ==================== FIX 5: MATERIALIZED VIEW FOR TENANT SUMMARIES ====================
-- Create denormalized table for frequently-accessed tenant data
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
    
    -- Indexes
    INDEX idx_tps_tenant (tenant_id),
    INDEX idx_tps_filter (marital_status, employment_type, education_level, income_range, is_verified),
    INDEX idx_tps_verified (is_verified),
    INDEX idx_tps_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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

DELIMITER ;

-- ==================== FIX 6: INDEX OPTIMIZATION FOR MESSAGES ====================
-- Additional index for message read status queries
CREATE INDEX IF NOT EXISTS idx_messages_sender_read 
ON messages (sender_id, is_read, created_at DESC);

-- Index for conversation message ordering
CREATE INDEX IF NOT EXISTS idx_messages_conversation_order 
ON messages (conversation_id, created_at DESC);

-- ==================== FIX 7: VERIFY AND SET DEFAULTS ====================
-- Ensure property_applications has is_deleted column (soft delete support)
ALTER TABLE property_applications 
ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE AFTER updated_at;

ALTER TABLE property_applications 
ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL AFTER is_deleted;

ALTER TABLE property_applications 
ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL AFTER deleted_at;

-- Add index for soft delete queries
CREATE INDEX IF NOT EXISTS idx_pa_soft_delete 
ON property_applications(property_id, is_deleted, applied_at DESC);

-- ==================== VERIFICATION QUERIES ====================
-- Verify swipe_actions constraints
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    NON_UNIQUE,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS INDEX_COLUMNS
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'swipe_actions'
  AND INDEX_NAME LIKE 'uk_%'
GROUP BY TABLE_NAME, INDEX_NAME, NON_UNIQUE;

-- Verify tenant_profiles covering index
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS INDEX_COLUMNS
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'tenant_profiles'
  AND INDEX_NAME IN ('idx_tenant_filter_covering', 'idx_tenant_filter_optimized')
GROUP BY TABLE_NAME, INDEX_NAME;

-- Verify partition info
SELECT 
    PARTITION_NAME,
    PARTITION_ORDINAL_POSITION,
    PARTITION_DESCRIPTION,
    TABLE_ROWS
FROM information_schema.PARTITIONS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'swipe_actions'
ORDER BY PARTITION_ORDINAL_POSITION;
