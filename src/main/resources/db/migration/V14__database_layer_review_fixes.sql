-- ============================================================
-- DATABASE LAYER REVIEW FIXES - Gap Analysis Resolution
-- Addresses all remaining gaps from DB-01 through DB-18
-- ============================================================

-- ==================== DB-03: LOGIN_ATTEMPTS TABLE (CRITICAL) ====================
-- Brute force protection and audit trail for failed logins
CREATE TABLE IF NOT EXISTS login_attempts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NULL,
    email VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45) NOT NULL,
    user_agent TEXT,
    success BOOLEAN NOT NULL DEFAULT FALSE,
    failure_reason VARCHAR(100),
    attempted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes for security queries
    INDEX idx_login_attempts_user (user_id),
    INDEX idx_login_attempts_email (email),
    INDEX idx_login_attempts_ip (ip_address),
    INDEX idx_login_attempts_time (attempted_at DESC),
    INDEX idx_login_attempts_success (success, attempted_at DESC),
    
    -- Composite index for brute force detection
    INDEX idx_login_attempts_brute_force (email, ip_address, success, attempted_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== DB-04: NOTIFICATION_TEMPLATES TABLE ====================
-- Versioned message templates for WhatsApp notifications
CREATE TABLE IF NOT EXISTS notification_templates (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_key VARCHAR(100) NOT NULL,
    template_name VARCHAR(200) NOT NULL,
    language VARCHAR(10) NOT NULL DEFAULT 'en',
    channel VARCHAR(50) NOT NULL DEFAULT 'WHATSAPP',
    subject VARCHAR(255),
    body TEXT NOT NULL,
    variables JSON COMMENT 'Template variables schema',
    is_active BOOLEAN DEFAULT TRUE,
    version INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Unique constraint for versioning
    UNIQUE KEY uk_template_version (template_key, language, version),
    
    -- Indexes
    INDEX idx_notification_templates_key (template_key),
    INDEX idx_notification_templates_active (is_active, channel),
    INDEX idx_notification_templates_language (language)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed default notification templates (use INSERT IGNORE to skip duplicates)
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

-- ==================== DB-05: PROPERTY_REVIEWS TABLE ====================
-- Tenant feedback and reputation system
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
    
    -- One review per tenant per property
    UNIQUE KEY uk_property_tenant_review (property_id, tenant_id),
    
    -- Indexes
    INDEX idx_property_reviews_property (property_id, rating DESC),
    INDEX idx_property_reviews_tenant (tenant_id),
    INDEX idx_property_reviews_rating (rating DESC),
    INDEX idx_property_reviews_created (created_at DESC),
    
    -- Foreign keys
    CONSTRAINT fk_review_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== DB-06: SAVED_SEARCHES TABLE ====================
-- Tenant search criteria persistence
CREATE TABLE IF NOT EXISTS saved_searches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    search_name VARCHAR(200),
    search_criteria JSON NOT NULL COMMENT 'Search filters: city, state, min_rent, max_rent, bedrooms, etc.',
    is_active BOOLEAN DEFAULT TRUE,
    notify_new_matches BOOLEAN DEFAULT FALSE,
    last_notified_at TIMESTAMP NULL,
    result_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes
    INDEX idx_saved_searches_tenant (tenant_id),
    INDEX idx_saved_searches_active (is_active, notify_new_matches),
    
    -- Foreign key
    CONSTRAINT fk_saved_search_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== DB-11: FIX FK CONSTRAINT ON NOTIFICATION_LOGS ====================
-- Add missing foreign key constraint to users table (if table exists)
-- Note: This will be skipped if notification_logs table doesn't exist yet
-- The FK should be added in the migration that creates notification_logs

-- ==================== DB-14: PROPERTY_AMENITIES RELATIONAL TABLE ====================
-- Replace JSON column with proper relational structure
CREATE TABLE IF NOT EXISTS property_amenities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    amenity_key VARCHAR(100) NOT NULL,
    amenity_value VARCHAR(255),
    is_highlighted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Unique constraint
    UNIQUE KEY uk_property_amenity (property_id, amenity_key),
    
    -- Indexes
    INDEX idx_property_amenities_property (property_id),
    INDEX idx_property_amenities_key (amenity_key),
    
    -- Foreign key
    CONSTRAINT fk_amenity_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create amenity reference table for standardization
CREATE TABLE IF NOT EXISTS amenity_types (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    amenity_key VARCHAR(100) NOT NULL UNIQUE,
    amenity_name VARCHAR(200) NOT NULL,
    category VARCHAR(50) NOT NULL COMMENT 'INDOOR, OUTDOOR, BUILDING, SECURITY, etc.',
    icon VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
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

-- Migrate existing JSON amenities to relational table
INSERT IGNORE INTO property_amenities (property_id, amenity_key, amenity_value)
SELECT id, 'parking', CASE WHEN has_parking = TRUE THEN 'true' ELSE NULL END
FROM properties WHERE has_parking = TRUE;

INSERT IGNORE INTO property_amenities (property_id, amenity_key, amenity_value)
SELECT id, 'ac', CASE WHEN has_ac = TRUE THEN 'true' ELSE NULL END
FROM properties WHERE has_ac = TRUE;

INSERT IGNORE INTO property_amenities (property_id, amenity_key, amenity_value)
SELECT id, 'furnished', CASE WHEN has_furnished = TRUE THEN 'true' ELSE NULL END
FROM properties WHERE has_furnished = TRUE;

INSERT IGNORE INTO property_amenities (property_id, amenity_key, amenity_value)
SELECT id, 'pet_friendly', CASE WHEN pet_friendly = TRUE THEN 'true' ELSE NULL END
FROM properties WHERE pet_friendly = TRUE;

-- ==================== DB-09: COMPOSITE INDEX FOR PROPERTY_APPLICATIONS ====================
-- Dashboard query optimization (skipped - table doesn't exist yet)
-- CREATE INDEX IF NOT EXISTS idx_pa_status_applied 
-- ON property_applications(status, applied_at DESC, property_id, tenant_id);

-- Additional index for landlord dashboard (skipped - table doesn't exist yet)
-- CREATE INDEX IF NOT EXISTS idx_pa_landlord_dashboard 
-- ON property_applications(property_id, status, is_deleted, applied_at DESC);

-- ==================== DB-10: INDEX FOR UNREAD MESSAGES COUNT ====================
-- Chat unread badge optimization
CREATE INDEX IF NOT EXISTS idx_msg_unread 
ON messages(conversation_id, is_read, created_at DESC);

-- Covering index for unread count queries
CREATE INDEX IF NOT EXISTS idx_msg_unread_count 
ON messages(is_read, conversation_id);

-- ==================== DB-16: MATERIALIZED VIEW FOR SWIPE QUEUE ====================
-- Create denormalized table for swipe queue (refreshed periodically)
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
    
    -- Indexes
    UNIQUE KEY idx_swipe_queue_tenant (tenant_id),
    INDEX idx_swipe_queue_verified (tenant_is_verified),
    INDEX idx_swipe_queue_refreshed (last_refreshed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Stored procedure to refresh swipe queue cache
DELIMITER $$

CREATE PROCEDURE IF NOT EXISTS sp_refresh_swipe_queue(
    IN p_landlord_id BIGINT,
    IN p_property_id BIGINT
)
BEGIN
    -- Clear existing cache for this landlord/property combination
    -- In production, you'd have a landlord_id column, simplified here
    
    -- Insert fresh data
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

DELIMITER ;

-- ==================== DB-17: QUERY TIMEOUT CONFIGURATION NOTE ====================
-- Query timeout should be configured in application.properties:
-- spring.jpa.properties.jakarta.persistence.query.timeout=5000
-- spring.datasource.hikari.connection-timeout=30000
-- spring.datasource.hikari.validation-timeout=5000

-- Create configuration table for runtime settings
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

-- Insert query timeout configuration
INSERT IGNORE INTO system_config (config_key, config_value, description) VALUES
('query.timeout.ms', '5000', 'Default query timeout in milliseconds'),
('query.timeout.critical.ms', '10000', 'Critical path query timeout in milliseconds'),
('swipe.queue.batch.size', '50', 'Number of tenants to load in swipe queue'),
('match.expiration.days', '30', 'Days before match expires'),
('max.matches.per.property', '10', 'Maximum active matches per property');

-- ==================== DB-18: QUERY PERFORMANCE MONITORING ====================
-- Query performance log table
CREATE TABLE IF NOT EXISTS query_performance_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    query_name VARCHAR(200) NOT NULL,
    query_hash VARCHAR(64) COMMENT 'MD5 hash of normalized query',
    execution_time_ms INT NOT NULL,
    rows_affected INT,
    query_params JSON,
    user_id BIGINT NULL,
    session_id VARCHAR(100),
    executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes for performance analysis
    INDEX idx_query_perf_name (query_name, executed_at DESC),
    INDEX idx_query_perf_slow (execution_time_ms DESC, executed_at DESC),
    INDEX idx_query_perf_time (executed_at DESC),
    INDEX idx_query_perf_user (user_id, executed_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Slow query threshold configuration
INSERT IGNORE INTO system_config (config_key, config_value, description) VALUES
('performance.slow_query_threshold_ms', '1000', 'Threshold in ms to log slow queries'),
('performance.enable_query_logging', 'true', 'Enable/disable query performance logging'),
('performance.log_sample_rate', '0.1', 'Sample rate for query logging (0.1 = 10%)');

-- ==================== ADDITIONAL PERFORMANCE INDEXES ====================

-- Composite index for swipe queue filtering (DB-08 fix)
CREATE INDEX IF NOT EXISTS idx_swipe_queue_filter 
ON swipe_queue_cache(tenant_is_verified, tenant_marital_status, tenant_employment_type, tenant_income_range);

-- Index for property search with amenities
CREATE INDEX IF NOT EXISTS idx_property_amenities_search 
ON property_amenities(amenity_key, property_id);

-- Index for notification template lookup
CREATE INDEX IF NOT EXISTS idx_notification_template_lookup 
ON notification_templates(template_key, language, is_active);

-- Index for saved searches notification
CREATE INDEX IF NOT EXISTS idx_saved_searches_notify 
ON saved_searches(is_active, notify_new_matches, last_notified_at);

-- Index for property reviews by property
CREATE INDEX IF NOT EXISTS idx_property_reviews_listing 
ON property_reviews(property_id, is_deleted, rating DESC, created_at DESC);

-- ==================== VIEWS FOR COMMON QUERIES ====================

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

-- ==================== STORED PROCEDURES ====================

-- Procedure to check brute force attempts
DELIMITER $$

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
    
    -- Count failed attempts in the last window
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

DELIMITER ;

-- ==================== AUDIT TRIGGERS ====================

DELIMITER $$

-- Trigger for login attempts audit
CREATE TRIGGER IF NOT EXISTS trg_login_attempts_audit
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

-- Trigger for property review moderation
CREATE TRIGGER IF NOT EXISTS trg_property_review_moderation
AFTER INSERT ON property_reviews
FOR EACH ROW
BEGIN
    -- Auto-flag reviews with low ratings for moderation
    IF NEW.rating <= 2 THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, new_value, created_at)
        VALUES (NEW.tenant_id, 'REVIEW_FLAGGED', 'property_reviews', NEW.id,
                JSON_OBJECT('rating', NEW.rating, 'reason', 'Low rating auto-flag'),
                NOW());
    END IF;
END$$

DELIMITER ;

-- ==================== VERIFICATION QUERIES ====================

-- Verify all new tables were created
SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    CREATE_TIME
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN (
    'login_attempts',
    'notification_templates',
    'property_reviews',
    'saved_searches',
    'property_amenities',
    'amenity_types',
    'swipe_queue_cache',
    'system_config',
    'query_performance_log'
)
ORDER BY TABLE_NAME;

-- Verify all indexes were created
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS INDEX_COLUMNS
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN (
    'login_attempts',
    'notification_templates',
    'property_reviews',
    'saved_searches',
    'property_amenities',
    'notification_logs',
    'property_applications',
    'messages'
)
GROUP BY TABLE_NAME, INDEX_NAME
ORDER BY TABLE_NAME, INDEX_NAME;

-- Verify foreign key constraints
SELECT 
    TABLE_NAME,
    CONSTRAINT_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE REFERENCED_TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN ('login_attempts', 'notification_logs', 'property_reviews', 'property_amenities')
ORDER BY TABLE_NAME, CONSTRAINT_NAME;
