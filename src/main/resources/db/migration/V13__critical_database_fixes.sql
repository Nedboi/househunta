-- ============================================================
-- CRITICAL DATABASE FIXES - Principal Engineer Audit
-- Addresses: Index optimization, JSON denormalization, 
-- auto-conversation creation, partitioning
-- ============================================================

-- ==================== FIX 1: OPTIMIZED COMPOSITE INDEX ====================
-- Drop the existing suboptimal index
DROP INDEX IF EXISTS idx_tenant_profiles_filter_primary ON tenant_profiles;

-- Create optimized composite index including date_of_birth for age filtering
CREATE INDEX IF NOT EXISTS idx_tenant_filter_optimized ON tenant_profiles 
(marital_status, employment_type, education_level, income_range, is_verified, date_of_birth);

-- Add additional targeted indexes for common query patterns
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_active_verified 
ON tenant_profiles (is_verified, date_of_birth);

-- ==================== FIX 2: DENORMALIZE JSON PREFERENCES ====================
-- Create relational tables for landlord preferences (replacing JSON columns)

-- Marital Status Preferences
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

-- Employment Type Preferences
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

-- Education Level Preferences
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

-- Migrate existing JSON data to relational tables
-- Marital Status
INSERT IGNORE INTO landlord_preference_marital_status (preference_id, status)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_marital_status, '$[0]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE preferred_marital_status IS NOT NULL AND preferred_marital_status != '[]';

-- Handle multiple values in JSON array
INSERT IGNORE INTO landlord_preference_marital_status (preference_id, status)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_marital_status, '$[1]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_marital_status) > 1;

INSERT IGNORE INTO landlord_preference_marital_status (preference_id, status)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_marital_status, '$[2]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_marital_status) > 2;

-- Employment Type
INSERT IGNORE INTO landlord_preference_employment_type (preference_id, employment_type)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_employment_type, '$[0]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE preferred_employment_type IS NOT NULL AND preferred_employment_type != '[]';

INSERT IGNORE INTO landlord_preference_employment_type (preference_id, employment_type)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_employment_type, '$[1]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_employment_type) > 1;

INSERT IGNORE INTO landlord_preference_employment_type (preference_id, employment_type)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_employment_type, '$[2]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_employment_type) > 2;

-- Education Level
INSERT IGNORE INTO landlord_preference_education_level (preference_id, education_level)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_education_level, '$[0]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE preferred_education_level IS NOT NULL AND preferred_education_level != '[]';

INSERT IGNORE INTO landlord_preference_education_level (preference_id, education_level)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_education_level, '$[1]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_education_level) > 1;

INSERT IGNORE INTO landlord_preference_education_level (preference_id, education_level)
SELECT id, REPLACE(REPLACE(REPLACE(JSON_UNQUOTE(JSON_EXTRACT(preferred_education_level, '$[2]')), '"', ''), '[', ''), ']', '')
FROM landlord_preferences 
WHERE JSON_LENGTH(preferred_education_level) > 2;

-- ==================== FIX 3: ADD CONVERSATION AUTO-CREATION ====================
-- Add match_id to conversations table for linking (if not exists)
SET @dbname = DATABASE();
SET @tablename = 'conversations';
SET @columnname = 'match_id';

SELECT COUNT(*) INTO @column_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
  AND TABLE_NAME = @tablename 
  AND COLUMN_NAME = @columnname;

SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE conversations ADD COLUMN IF NOT EXISTS match_id BIGINT NULL AFTER id',
    'SELECT ''Column match_id already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add index for match_id (if not exists)
SET @index_name = 'idx_conversations_match';
SELECT COUNT(*) INTO @index_exists 
FROM information_schema.STATISTICS 
WHERE TABLE_SCHEMA = @dbname 
  AND TABLE_NAME = @tablename 
  AND INDEX_NAME = @index_name;

SET @sql = IF(@index_exists = 0,
    'ALTER TABLE conversations ADD INDEX idx_conversations_match (match_id)',
    'SELECT ''Index idx_conversations_match already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add FK constraint (if not exists)
SET @fk_name = 'fk_conversation_match';
SELECT COUNT(*) INTO @fk_exists 
FROM information_schema.TABLE_CONSTRAINTS 
WHERE TABLE_SCHEMA = @dbname 
  AND TABLE_NAME = @tablename 
  AND CONSTRAINT_NAME = @fk_name;

SET @sql = IF(@fk_exists = 0,
    'ALTER TABLE conversations ADD CONSTRAINT fk_conversation_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL',
    'SELECT ''FK fk_conversation_match already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Create stored procedure for atomic match creation with conversation
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_create_match$$

CREATE PROCEDURE sp_create_match(
    IN p_property_id BIGINT,
    IN p_landlord_id BIGINT,
    IN p_tenant_id BIGINT,
    OUT p_match_id BIGINT,
    OUT p_status VARCHAR(50)
)
BEGIN
    DECLARE v_existing_match_id BIGINT;
    DECLARE v_application_exists INT DEFAULT 0;
    DECLARE v_property_available BOOLEAN DEFAULT FALSE;
    DECLARE v_has_capacity BOOLEAN DEFAULT FALSE;
    DECLARE v_is_blocked BOOLEAN DEFAULT FALSE;
    DECLARE v_conversation_id BIGINT;
    
    -- Declare handler for errors
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_match_id = NULL;
        SET p_status = 'ERROR';
    END;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Check if match already exists
    SELECT id INTO v_existing_match_id
    FROM swipe_matches
    WHERE property_id = p_property_id 
      AND landlord_id = p_landlord_id 
      AND tenant_id = p_tenant_id
    FOR UPDATE;
    
    IF v_existing_match_id IS NOT NULL THEN
        SET p_match_id = v_existing_match_id;
        SET p_status = 'ALREADY_MATCHED';
        COMMIT;
    ELSE
        -- Check if tenant is blocked
        SELECT COUNT(*) > 0 INTO v_is_blocked
        FROM blocked_users
        WHERE (blocker_id = p_landlord_id AND blocked_id = p_tenant_id)
           OR (blocker_id = p_tenant_id AND blocked_id = p_landlord_id);
        
        IF v_is_blocked THEN
            SET p_match_id = NULL;
            SET p_status = 'USER_BLOCKED';
            COMMIT;
        ELSE
            -- Check if tenant has applied
            SELECT COUNT(*) > 0 INTO v_application_exists
            FROM property_applications
            WHERE property_id = p_property_id 
              AND tenant_id = p_tenant_id
              AND (is_deleted IS NULL OR is_deleted = FALSE);
            
            IF NOT v_application_exists THEN
                SET p_match_id = NULL;
                SET p_status = 'NO_APPLICATION';
                COMMIT;
            ELSE
                -- Check property availability and capacity
                SELECT is_available, COALESCE(current_matches, 0) < COALESCE(max_matches, 10) 
                INTO v_property_available, v_has_capacity
                FROM properties
                WHERE id = p_property_id
                FOR UPDATE;
                
                IF NOT v_property_available THEN
                    SET p_match_id = NULL;
                    SET p_status = 'PROPERTY_UNAVAILABLE';
                    COMMIT;
                ELSEIF NOT v_has_capacity THEN
                    SET p_match_id = NULL;
                    SET p_status = 'MAX_MATCHES_REACHED';
                    COMMIT;
                ELSE
                    -- Create the match
                    INSERT INTO swipe_matches (property_id, landlord_id, tenant_id, match_status, created_at)
                    VALUES (p_property_id, p_landlord_id, p_tenant_id, 'ACTIVE', NOW());
                    
                    SET p_match_id = LAST_INSERT_ID();
                    
                    -- Auto-create conversation
                    INSERT INTO conversations (match_id, user1_id, user2_id, created_at)
                    VALUES (p_match_id, p_landlord_id, p_tenant_id, NOW());
                    
                    SET v_conversation_id = LAST_INSERT_ID();
                    
                    -- Update application status
                    UPDATE property_applications
                    SET status = 'MATCHED',
                        matched_at = NOW(),
                        match_id = p_match_id
                    WHERE property_id = p_property_id 
                      AND tenant_id = p_tenant_id;
                    
                    -- Increment property match count
                    UPDATE properties
                    SET current_matches = COALESCE(current_matches, 0) + 1
                    WHERE id = p_property_id;
                    
                    SET p_status = 'SUCCESS';
                    COMMIT;
                END IF;
            END IF;
        END IF;
    END IF;
END$$

DELIMITER ;

-- ==================== FIX 4: ADD PARTITIONING COLUMNS ====================
-- Add created_date column for future partitioning (if not exists)
SET @dbname = DATABASE();
SET @tablename = 'swipe_actions';
SET @columnname = 'created_date';

SELECT COUNT(*) INTO @column_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
  AND TABLE_NAME = @tablename 
  AND COLUMN_NAME = @columnname;

SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE swipe_actions ADD COLUMN IF NOT EXISTS created_date DATE NOT NULL DEFAULT (DATE(created_at)) AFTER created_at',
    'SELECT ''Column created_date already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Update existing records
UPDATE swipe_actions SET created_date = DATE(created_at) WHERE created_date IS NULL;

-- Add message_date column for future partitioning (if not exists)
SET @tablename = 'messages';
SET @columnname = 'message_date';

SELECT COUNT(*) INTO @column_exists 
FROM information_schema.COLUMNS 
WHERE TABLE_SCHEMA = @dbname 
  AND TABLE_NAME = @tablename 
  AND COLUMN_NAME = @columnname;

SET @sql = IF(@column_exists = 0, 
    'ALTER TABLE messages ADD COLUMN IF NOT EXISTS message_date DATE NOT NULL DEFAULT (DATE(created_at)) AFTER created_at',
    'SELECT ''Column message_date already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Update existing records
UPDATE messages SET message_date = DATE(created_at) WHERE message_date IS NULL;

-- ==================== FIX 5: ADD MISSING COLUMNS ====================
-- Add max_matches and current_matches to properties if missing
ALTER TABLE properties 
ADD COLUMN IF NOT EXISTS max_matches INT DEFAULT 10 AFTER listing_status,
ADD COLUMN IF NOT EXISTS current_matches INT DEFAULT 0 AFTER max_matches;

-- Update current_matches from existing data
UPDATE properties p
SET current_matches = (
    SELECT COUNT(*)
    FROM swipe_matches sm
    WHERE sm.property_id = p.id AND sm.match_status = 'ACTIVE'
);

-- Add expires_at to swipe_matches if missing
ALTER TABLE swipe_matches
ADD COLUMN IF NOT EXISTS expires_at TIMESTAMP NULL AFTER match_status;

-- Set default expiration for existing active matches
UPDATE swipe_matches 
SET expires_at = DATE_ADD(created_at, INTERVAL 30 DAY)
WHERE expires_at IS NULL AND match_status = 'ACTIVE';

-- ==================== FIX 6: ADD MISSING INDEXES ====================
-- Performance indexes for common queries
CREATE INDEX IF NOT EXISTS idx_swipe_matches_active 
ON swipe_matches (match_status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_property_applications_status 
ON property_applications (property_id, status, applied_at DESC);

CREATE INDEX IF NOT EXISTS idx_messages_unread 
ON messages (conversation_id, is_read, created_at DESC);

-- Add last_message_at column to conversations if missing
ALTER TABLE conversations 
ADD COLUMN IF NOT EXISTS last_message_at TIMESTAMP NULL AFTER updated_at;

CREATE INDEX IF NOT EXISTS idx_conversations_user_active 
ON conversations (user1_id, user2_id, last_message_at DESC);

-- Index for match expiration cleanup job
CREATE INDEX IF NOT EXISTS idx_swipe_matches_expiration 
ON swipe_matches (match_status, expires_at);

-- ==================== FIX 7: ADD AUDIT TRIGGERS ====================
-- Auto-update updated_at timestamp
DELIMITER $$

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

DELIMITER ;

-- ==================== VERIFICATION ====================
-- Verify indexes were created
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS INDEX_COLUMNS
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('tenant_profiles', 'landlord_preferences', 'swipe_matches', 'conversations')
GROUP BY TABLE_NAME, INDEX_NAME
ORDER BY TABLE_NAME, INDEX_NAME;
