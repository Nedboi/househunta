-- ============================================================
-- CONSOLIDATED GAP RESOLUTION - V28
-- Merges V26 property_alerts and V26 resolve_deep_gap_analysis
-- Addresses: last_active_at, read_at, FK constraints, swipe re-swipe, conversations, metrics
-- ============================================================

-- ==================== FIX 1: ADD last_active_at TO USERS ====================
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS last_active_at DATETIME NULL AFTER updated_at;

CREATE INDEX IF NOT EXISTS idx_users_last_active 
ON users (last_active_at DESC);

CREATE INDEX IF NOT EXISTS idx_users_online 
ON users (is_active, last_active_at);

UPDATE users 
SET last_active_at = updated_at 
WHERE last_active_at IS NULL;

-- ==================== FIX 2: ADD read_at TO MESSAGES TABLE ====================
ALTER TABLE messages 
ADD COLUMN IF NOT EXISTS read_at DATETIME NULL AFTER is_read;

CREATE INDEX IF NOT EXISTS idx_messages_read_status 
ON messages (conversation_id, is_read, read_at);

UPDATE messages 
SET read_at = created_at 
WHERE is_read = TRUE AND read_at IS NULL;

-- ==================== FIX 3: ADD deleted_by FK CONSTRAINT ====================
ALTER TABLE users 
ADD CONSTRAINT fk_users_deleted_by 
FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE landlord_profiles 
ADD CONSTRAINT fk_landlord_profiles_deleted_by 
FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE tenant_profiles 
ADD CONSTRAINT fk_tenant_profiles_deleted_by 
FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL;

ALTER TABLE properties 
ADD CONSTRAINT fk_properties_deleted_by 
FOREIGN KEY (deleted_by) REFERENCES users(id) ON DELETE SET NULL;

-- ==================== FIX 4: IMPROVE SWIPE_ACTIONS FOR RE-SWIPES ====================
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    description VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_system_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO system_config (config_key, config_value, description) 
VALUES ('re_swipe_allowed_after_hours', '24', 'Hours before a user can re-swipe on the same property/tenant combination');

ALTER TABLE swipe_actions DROP INDEX IF EXISTS uk_swipe_actions_unique;
ALTER TABLE swipe_actions DROP INDEX IF EXISTS uk_swipe_actions_batch;

ALTER TABLE swipe_actions 
ADD COLUMN IF NOT EXISTS swipe_batch_id VARCHAR(36) NULL AFTER created_date;

UPDATE swipe_actions 
SET swipe_batch_id = UUID()
WHERE swipe_batch_id IS NULL;

ALTER TABLE swipe_actions 
ADD UNIQUE KEY uk_swipe_actions_batch (property_id, landlord_id, tenant_id, swipe_direction, swipe_batch_id);

CREATE INDEX IF NOT EXISTS idx_swipe_actions_re_swipe_check 
ON swipe_actions (property_id, landlord_id, tenant_id, swipe_direction, created_at DESC);

-- ==================== FIX 5: ADD LAST_MESSAGE_AT TO CONVERSATIONS ====================
ALTER TABLE conversations 
ADD COLUMN IF NOT EXISTS last_message_at DATETIME NULL AFTER match_id;

ALTER TABLE conversations 
ADD COLUMN IF NOT EXISTS last_message_preview VARCHAR(255) NULL AFTER last_message_at;

CREATE INDEX IF NOT EXISTS idx_conversations_last_message 
ON conversations (user1_id, user2_id, last_message_at DESC);

UPDATE conversations c
SET last_message_at = (
    SELECT MAX(m.created_at)
    FROM messages m
    WHERE m.conversation_id = c.id
),
last_message_preview = (
    SELECT SUBSTRING(m.content, 1, 100)
    FROM messages m
    WHERE m.conversation_id = c.id
    ORDER BY m.created_at DESC
    LIMIT 1
)
WHERE last_message_at IS NULL;

-- ==================== FIX 6: ADD PROPERTY APPLICATION METRICS ====================
ALTER TABLE properties 
ADD COLUMN IF NOT EXISTS total_applications INT DEFAULT 0 AFTER current_matches;

ALTER TABLE properties 
ADD COLUMN IF NOT EXISTS pending_applications INT DEFAULT 0 AFTER total_applications;

UPDATE properties p
SET 
    total_applications = (
        SELECT COUNT(*)
        FROM property_applications pa
        WHERE pa.property_id = p.id AND (pa.is_deleted IS NULL OR pa.is_deleted = FALSE)
    ),
    pending_applications = (
        SELECT COUNT(*)
        FROM property_applications pa
        WHERE pa.property_id = p.id 
          AND pa.status = 'PENDING'
          AND (pa.is_deleted IS NULL OR pa.is_deleted = FALSE)
    );

-- ==================== FIX 7: ADD TENANT PROFILE METRICS ====================
ALTER TABLE tenant_profiles 
ADD COLUMN IF NOT EXISTS total_swipes INT DEFAULT 0 AFTER profile_completeness_score;

ALTER TABLE tenant_profiles 
ADD COLUMN IF NOT EXISTS total_applications INT DEFAULT 0 AFTER total_swipes;

ALTER TABLE tenant_profiles 
ADD COLUMN IF NOT EXISTS total_matches INT DEFAULT 0 AFTER total_applications;

UPDATE tenant_profiles tp
SET 
    total_swipes = (
        SELECT COUNT(*)
        FROM swipe_actions sa
        WHERE sa.tenant_id = tp.user_id
    ),
    total_applications = (
        SELECT COUNT(*)
        FROM property_applications pa
        WHERE pa.tenant_id = tp.user_id AND (pa.is_deleted IS NULL OR pa.is_deleted = FALSE)
    ),
    total_matches = (
        SELECT COUNT(*)
        FROM swipe_matches sm
        WHERE sm.tenant_id = tp.user_id AND sm.match_status = 'ACTIVE'
    );

-- ==================== FIX 8: ADD LANDLORD PROFILE METRICS ====================
ALTER TABLE landlord_profiles 
ADD COLUMN IF NOT EXISTS total_properties INT DEFAULT 0 AFTER kyc_status;

ALTER TABLE landlord_profiles 
ADD COLUMN IF NOT EXISTS total_matches INT DEFAULT 0 AFTER total_properties;

UPDATE landlord_profiles lp
SET 
    total_properties = (
        SELECT COUNT(*)
        FROM properties p
        WHERE p.landlord_id = lp.user_id AND (p.is_deleted IS NULL OR p.is_deleted = FALSE)
    ),
    total_matches = (
        SELECT COUNT(*)
        FROM swipe_matches sm
        WHERE sm.landlord_id = lp.user_id AND sm.match_status = 'ACTIVE'
    );

-- ==================== FIX 9: IMPROVE SWIPE_MATCHES TABLE ====================
ALTER TABLE swipe_matches 
ADD COLUMN IF NOT EXISTS conversation_id BIGINT NULL AFTER tenant_id;

ALTER TABLE swipe_matches 
ADD CONSTRAINT fk_swipe_matches_conversation 
FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_swipe_matches_conversation 
ON swipe_matches (conversation_id);

UPDATE swipe_matches sm
SET conversation_id = (
    SELECT c.id
    FROM conversations c
    WHERE c.match_id = sm.id
    LIMIT 1
)
WHERE conversation_id IS NULL;

-- ==================== FIX 10: ADD COMPOSITE INDEX FOR MATCH LOOKUPS ====================
CREATE INDEX IF NOT EXISTS idx_swipe_matches_user_lookup 
ON swipe_matches (landlord_id, tenant_id, match_status, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_swipe_matches_property_lookup 
ON swipe_matches (property_id, match_status, created_at DESC);

-- ==================== FIX 11: ADD APPLICATION STATUS TRACKING ====================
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

-- ==================== FIX 12: ADD NOTIFICATION PREFERENCES ====================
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

INSERT IGNORE INTO user_notification_preferences (user_id)
SELECT id FROM users WHERE is_deleted = FALSE;

-- ==================== PROPERTY ALERTS TABLE ====================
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

-- ==================== ADD PROPERTY_ALERTS COLUMN TO USERS ====================
ALTER TABLE users
ADD COLUMN IF NOT EXISTS property_alerts_enabled BOOLEAN NOT NULL DEFAULT TRUE AFTER whatsapp_opt_out;

-- ==================== ADD NOTIFY ON NEW PROPERTY TO TENANT_PROFILES ====================
ALTER TABLE tenant_profiles
ADD COLUMN IF NOT EXISTS notify_on_new_property BOOLEAN NOT NULL DEFAULT TRUE AFTER profile_completeness_score;

-- ==================== ADD LAST_ALERT_SENT_AT TO SAVED_SEARCHES ====================
ALTER TABLE saved_searches
ADD COLUMN IF NOT EXISTS last_alert_sent_at DATETIME NULL AFTER last_notified_at;

-- ==================== VERIFICATION ====================
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    COLUMN_TYPE,
    IS_NULLABLE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME IN ('users', 'messages', 'swipe_actions', 'conversations', 'swipe_matches')
  AND COLUMN_NAME IN ('last_active_at', 'read_at', 'swipe_batch_id', 'last_message_at', 'conversation_id')
ORDER BY TABLE_NAME, COLUMN_NAME;

SELECT 
    TABLE_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = DATABASE()
  AND CONSTRAINT_NAME LIKE 'fk_%deleted_by%'
ORDER BY TABLE_NAME;
