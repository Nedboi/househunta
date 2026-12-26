-- ============================================================
-- CRITICAL PRODUCTION FIXES - MUST RUN BEFORE LAUNCH
-- This migration addresses all critical issues identified in audit
-- ============================================================

-- ============================================================
-- 1. ADD MATCH_ID TO CONVERSATIONS (Fix orphaned chats)
-- ============================================================
ALTER TABLE conversations 
ADD COLUMN IF NOT EXISTS match_id BIGINT NULL AFTER id;

ALTER TABLE conversations DROP FOREIGN KEY IF EXISTS fk_conversation_match;
ALTER TABLE conversations 
ADD CONSTRAINT fk_conversation_match 
FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_conversations_match ON conversations(match_id);

-- ============================================================
-- 2. ADD MESSAGE_TYPE FOR RICH MESSAGING
-- ============================================================
ALTER TABLE messages 
ADD COLUMN IF NOT EXISTS message_type VARCHAR(50) DEFAULT 'TEXT' AFTER content;

ALTER TABLE messages 
ADD COLUMN IF NOT EXISTS metadata JSON NULL AFTER message_type;

-- ============================================================
-- 3. ADD SOFT DELETE TO SWIPE_ACTIONS (Undo functionality)
-- ============================================================
ALTER TABLE swipe_actions 
ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE;

ALTER TABLE swipe_actions 
ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL;

CREATE INDEX IF NOT EXISTS idx_swipe_actions_deleted ON swipe_actions(is_deleted);

-- ============================================================
-- 4. CREATE PROPERTY_IMAGES TABLE (Proper image management)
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
    INDEX idx_property_images_order (property_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Migrate existing JSON images to property_images table
-- (This would need to be done via application logic after migration)

-- ============================================================
-- 5. CREATE BLOCKED_USERS TABLE (User safety)
-- ============================================================
CREATE TABLE IF NOT EXISTS blocked_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_block_blocker FOREIGN KEY (blocker_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_block_blocked FOREIGN KEY (blocked_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_block UNIQUE (blocker_id, blocked_id),
    INDEX idx_blocked_users_blocker (blocker_id),
    INDEX idx_blocked_users_blocked (blocked_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 6. CREATE USER_SESSIONS TABLE (Session management)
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
    INDEX idx_user_sessions_active (is_active, expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- 7. CREATE NOTIFICATION_PREFERENCES TABLE (Granular control)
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
-- 8. CREATE TENANT_VERIFICATION_DOCUMENTS TABLE (KYC support)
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
-- 9. ADD APPLICATION_STATUS TO PROPERTY_APPLICATIONS
-- ============================================================
ALTER TABLE property_applications
ADD COLUMN IF NOT EXISTS matched_at TIMESTAMP NULL AFTER status;

ALTER TABLE property_applications
ADD COLUMN IF NOT EXISTS match_id BIGINT NULL AFTER matched_at;

ALTER TABLE property_applications DROP FOREIGN KEY IF EXISTS fk_application_match;
ALTER TABLE property_applications
ADD CONSTRAINT fk_application_match 
FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_applications_match ON property_applications(match_id);

-- ============================================================
-- 10. ADD EXPIRATION TO SWIPE_MATCHES
-- ============================================================
ALTER TABLE swipe_matches
ADD COLUMN IF NOT EXISTS expires_at TIMESTAMP NULL AFTER match_status;

ALTER TABLE swipe_matches
ADD COLUMN IF NOT EXISTS expired_at TIMESTAMP NULL AFTER expires_at;

CREATE INDEX IF NOT EXISTS idx_swipe_matches_expires ON swipe_matches(expires_at, match_status);

-- ============================================================
-- 11. ADD PROPERTY CAPACITY TRACKING
-- ============================================================
ALTER TABLE properties
ADD COLUMN IF NOT EXISTS max_matches INT DEFAULT 10 AFTER is_available;

ALTER TABLE properties
ADD COLUMN IF NOT EXISTS current_matches INT DEFAULT 0 AFTER max_matches;

-- ============================================================
-- 12. ADD PROFILE SNAPSHOT FOR APPLICATIONS
-- ============================================================
ALTER TABLE property_applications
ADD COLUMN IF NOT EXISTS tenant_profile_snapshot JSON NULL AFTER cover_letter;

-- ============================================================
-- 13. ADD TOKEN VERSION FOR INVALIDATION
-- ============================================================
ALTER TABLE users
ADD COLUMN IF NOT EXISTS token_version INT DEFAULT 0 AFTER is_active;

-- ============================================================
-- 14. ADD CONSENT TRACKING FOR WHATSAPP
-- ============================================================
ALTER TABLE users
ADD COLUMN IF NOT EXISTS whatsapp_consent_at TIMESTAMP NULL AFTER whatsapp_opt_in;

ALTER TABLE users
ADD COLUMN IF NOT EXISTS whatsapp_consent_version VARCHAR(20) NULL AFTER whatsapp_consent_at;

-- ============================================================
-- 15. CRITICAL PERFORMANCE INDEXES
-- ============================================================

-- Composite index for match lookup (most critical query)
CREATE INDEX IF NOT EXISTS idx_swipe_matches_lookup 
ON swipe_matches(property_id, landlord_id, tenant_id, match_status);

-- Covering index for chat pagination
CREATE INDEX IF NOT EXISTS idx_messages_chat_pagination 
ON messages(conversation_id, created_at DESC, id, sender_id, content(100));

-- Index for blocked user checks
CREATE INDEX IF NOT EXISTS idx_swipe_actions_active 
ON swipe_actions(property_id, landlord_id, tenant_id, is_deleted);

-- Index for application status queries
CREATE INDEX IF NOT EXISTS idx_applications_status_landlord 
ON property_applications(property_id, status, is_deleted, applied_at DESC);

-- Index for expired matches cleanup
CREATE INDEX IF NOT EXISTS idx_swipe_matches_cleanup 
ON swipe_matches(match_status, expires_at);

-- Index for session cleanup
CREATE INDEX IF NOT EXISTS idx_sessions_cleanup 
ON user_sessions(is_active, expires_at);

-- ============================================================
-- 16. ADD AUDIT TRIGGERS FOR CRITICAL TABLES
-- ============================================================

-- Trigger for swipe_actions audit
DROP TRIGGER IF EXISTS trg_swipe_actions_audit;
DELIMITER //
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
END//
DELIMITER ;

-- Trigger for match status changes
DROP TRIGGER IF EXISTS trg_swipe_matches_audit;
DELIMITER //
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
END//
DELIMITER ;

-- ============================================================
-- 17. ADD DATA INTEGRITY CONSTRAINTS
-- ============================================================

-- Ensure conversations have either match_id or are system conversations
ALTER TABLE conversations DROP CONSTRAINT IF EXISTS chk_conversation_type;
ALTER TABLE conversations
ADD CONSTRAINT chk_conversation_type 
CHECK (match_id IS NOT NULL OR (user1_id IS NOT NULL AND user2_id IS NOT NULL));

-- Ensure property images have valid display order
ALTER TABLE property_images DROP CONSTRAINT IF EXISTS chk_display_order;
ALTER TABLE property_images
ADD CONSTRAINT chk_display_order 
CHECK (display_order >= 0 AND display_order <= 100);

-- Ensure match expiration is in the future when created
-- (This would be enforced at application level)

-- ============================================================
-- 18. CREATE VIEWS FOR COMMON QUERIES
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

-- ============================================================
-- 19. ADD STORED PROCEDURES FOR CRITICAL OPERATIONS
-- ============================================================

DELIMITER //

-- Procedure to safely create a match with all validations
CREATE PROCEDURE sp_create_match(
    IN p_property_id BIGINT,
    IN p_landlord_id BIGINT,
    IN p_tenant_id BIGINT,
    OUT p_match_id BIGINT,
    OUT p_status VARCHAR(50)
)
BEGIN
    DECLARE v_existing_match_id BIGINT;
    DECLARE v_property_available BOOLEAN;
    DECLARE v_current_matches INT;
    DECLARE v_max_matches INT;
    DECLARE v_application_exists BOOLEAN;
    DECLARE v_tenant_blocked BOOLEAN;
    DECLARE v_landlord_blocked BOOLEAN;
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_match_id = NULL;
        SET p_status = 'ERROR';
    END;
    
    START TRANSACTION;
    
    -- Check if tenant is blocked by landlord
    SELECT COUNT(*) > 0 INTO v_tenant_blocked
    FROM blocked_users
    WHERE blocker_id = p_landlord_id AND blocked_id = p_tenant_id;
    
    IF v_tenant_blocked THEN
        SET p_match_id = NULL;
        SET p_status = 'TENANT_BLOCKED';
        ROLLBACK;
    ELSE
        -- Check if landlord is blocked by tenant
        SELECT COUNT(*) > 0 INTO v_landlord_blocked
        FROM blocked_users
        WHERE blocker_id = p_tenant_id AND blocked_id = p_landlord_id;
        
        IF v_landlord_blocked THEN
            SET p_match_id = NULL;
            SET p_status = 'LANDLORD_BLOCKED';
            ROLLBACK;
        ELSE
            -- Check for existing match
            SELECT id INTO v_existing_match_id
            FROM swipe_matches
            WHERE property_id = p_property_id 
            AND landlord_id = p_landlord_id 
            AND tenant_id = p_tenant_id
            AND match_status = 'ACTIVE'
            FOR UPDATE;
            
            IF v_existing_match_id IS NOT NULL THEN
                SET p_match_id = v_existing_match_id;
                SET p_status = 'ALREADY_MATCHED';
                COMMIT;
            ELSE
                -- Check property availability and capacity
                SELECT is_available, current_matches, max_matches 
                INTO v_property_available, v_current_matches, v_max_matches
                FROM properties
                WHERE id = p_property_id
                FOR UPDATE;
                
                IF NOT v_property_available THEN
                    SET p_match_id = NULL;
                    SET p_status = 'PROPERTY_UNAVAILABLE';
                    ROLLBACK;
                ELSEIF v_current_matches >= v_max_matches THEN
                    SET p_match_id = NULL;
                    SET p_status = 'MAX_MATCHES_REACHED';
                    ROLLBACK;
                ELSE
                    -- Check if tenant applied
                    SELECT COUNT(*) > 0 INTO v_application_exists
                    FROM property_applications
                    WHERE property_id = p_property_id 
                    AND tenant_id = p_tenant_id
                    AND is_deleted = FALSE;
                    
                    IF NOT v_application_exists THEN
                        SET p_match_id = NULL;
                        SET p_status = 'NO_APPLICATION';
                        ROLLBACK;
                    ELSE
                        -- Create the match
                        INSERT INTO swipe_matches (property_id, landlord_id, tenant_id, match_status, expires_at)
                        VALUES (p_property_id, p_landlord_id, p_tenant_id, 'ACTIVE', DATE_ADD(NOW(), INTERVAL 30 DAY));
                        
                        SET p_match_id = LAST_INSERT_ID();
                        
                        -- Update property match count
                        UPDATE properties 
                        SET current_matches = current_matches + 1
                        WHERE id = p_property_id;
                        
                        -- Update application status
                        UPDATE property_applications
                        SET status = 'MATCHED', matched_at = NOW(), match_id = p_match_id
                        WHERE property_id = p_property_id 
                        AND tenant_id = p_tenant_id
                        AND is_deleted = FALSE;
                        
                        -- Create conversation
                        INSERT INTO conversations (match_id, user1_id, user2_id)
                        VALUES (p_match_id, p_landlord_id, p_tenant_id);
                        
                        SET p_status = 'SUCCESS';
                        COMMIT;
                    END IF;
                END IF;
            END IF;
        END IF;
    END IF;
END//

-- Procedure to safely undo a swipe
CREATE PROCEDURE sp_undo_swipe(
    IN p_landlord_id BIGINT,
    IN p_tenant_id BIGINT,
    IN p_property_id BIGINT,
    OUT p_success BOOLEAN
)
BEGIN
    DECLARE v_swipe_id BIGINT;
    DECLARE v_swipe_direction VARCHAR(50);
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_success = FALSE;
    END;
    
    START TRANSACTION;
    
    -- Find the most recent swipe
    SELECT id, swipe_direction INTO v_swipe_id, v_swipe_direction
    FROM swipe_actions
    WHERE landlord_id = p_landlord_id
    AND tenant_id = p_tenant_id
    AND property_id = p_property_id
    AND is_deleted = FALSE
    ORDER BY created_at DESC
    LIMIT 1
    FOR UPDATE;
    
    IF v_swipe_id IS NULL THEN
        SET p_success = FALSE;
        ROLLBACK;
    ELSE
        -- Soft delete the swipe
        UPDATE swipe_actions
        SET is_deleted = TRUE, deleted_at = NOW()
        WHERE id = v_swipe_id;
        
        -- If it was a LIKE, check if we need to remove match
        IF v_swipe_direction = 'RIGHT' THEN
            -- Remove match if it exists
            UPDATE swipe_matches
            SET match_status = 'UNMATCHED', expired_at = NOW()
            WHERE property_id = p_property_id
            AND landlord_id = p_landlord_id
            AND tenant_id = p_tenant_id
            AND match_status = 'ACTIVE';
            
            -- Update property match count
            UPDATE properties
            SET current_matches = GREATEST(0, current_matches - 1)
            WHERE id = p_property_id;
        END IF;
        
        SET p_success = TRUE;
        COMMIT;
    END IF;
END//

DELIMITER ;

-- ============================================================
-- 20. FINAL VERIFICATION QUERIES
-- ============================================================

-- Verify all foreign keys are in place
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    CONSTRAINT_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE REFERENCED_TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN ('conversations', 'messages', 'swipe_matches', 'property_applications')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- Verify all indexes are created
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS COLUMNS
FROM INFORMATION_SCHEMA.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
AND TABLE_NAME IN ('swipe_matches', 'messages', 'swipe_actions', 'property_applications', 'conversations')
GROUP BY TABLE_NAME, INDEX_NAME
ORDER BY TABLE_NAME, INDEX_NAME;
