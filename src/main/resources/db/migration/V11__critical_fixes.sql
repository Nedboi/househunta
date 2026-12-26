-- ============================================================
-- CRITICAL FIXES - Must run before production
-- ============================================================

-- FIX 1: Add match_id to conversations for proper linkage
ALTER TABLE conversations ADD COLUMN IF NOT EXISTS match_id BIGINT NULL;
ALTER TABLE conversations DROP FOREIGN KEY IF EXISTS fk_conversation_match;
ALTER TABLE conversations ADD CONSTRAINT fk_conversation_match 
    FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE CASCADE;
CREATE INDEX IF NOT EXISTS idx_conversations_match ON conversations(match_id);

-- FIX 2: Add soft delete to swipe_actions for undo functionality
ALTER TABLE swipe_actions ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE;
ALTER TABLE swipe_actions ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL;
CREATE INDEX IF NOT EXISTS idx_swipe_actions_active ON swipe_actions(property_id, landlord_id, tenant_id, is_deleted);

-- FIX 3: Add composite index for match lookup (critical performance)
CREATE INDEX IF NOT EXISTS idx_match_lookup ON swipe_matches(property_id, landlord_id, tenant_id, match_status);

-- FIX 4: Create blocked_users table for safety
CREATE TABLE IF NOT EXISTS blocked_users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    reason VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_block (blocker_id, blocked_id),
    FOREIGN KEY (blocker_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (blocked_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_blocked_users_blocker (blocker_id),
    INDEX idx_blocked_users_blocked (blocked_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- FIX 5: Add message_type for rich messaging support
ALTER TABLE messages ADD COLUMN IF NOT EXISTS message_type VARCHAR(50) DEFAULT 'TEXT';
ALTER TABLE messages ADD COLUMN IF NOT EXISTS metadata JSON NULL;

-- FIX 6: Add token version for session invalidation
ALTER TABLE users ADD COLUMN IF NOT EXISTS token_version INT DEFAULT 1;

-- FIX 7: Add consent tracking for GDPR compliance
ALTER TABLE users ADD COLUMN IF NOT EXISTS consent_timestamp TIMESTAMP NULL;
ALTER TABLE users ADD COLUMN IF NOT EXISTS consent_version VARCHAR(20) NULL;

-- FIX 8: Create property_images table (replace JSON storage)
CREATE TABLE IF NOT EXISTS property_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    display_order INT DEFAULT 0,
    is_primary BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    INDEX idx_property_images_property (property_id, display_order),
    INDEX idx_property_images_primary (property_id, is_primary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- FIX 9: Add match expiration support
ALTER TABLE swipe_matches ADD COLUMN IF NOT EXISTS expires_at TIMESTAMP NULL;
ALTER TABLE swipe_matches ADD COLUMN IF NOT EXISTS expired_by BIGINT NULL;
CREATE INDEX IF NOT EXISTS idx_swipe_matches_expires ON swipe_matches(expires_at, match_status);

-- FIX 10: Add indexes for property_applications (performance)
CREATE INDEX IF NOT EXISTS idx_property_applications_property_tenant ON property_applications(property_id, tenant_id, status);
CREATE INDEX IF NOT EXISTS idx_property_applications_status ON property_applications(status, applied_at);

-- FIX 11: Add application withdrawal support
ALTER TABLE property_applications ADD COLUMN IF NOT EXISTS withdrawn_at TIMESTAMP NULL;
ALTER TABLE property_applications ADD COLUMN IF NOT EXISTS withdrawal_reason VARCHAR(255) NULL;

-- FIX 12: Create stored procedure for atomic match creation
DELIMITER //

CREATE PROCEDURE IF NOT EXISTS sp_create_match(
    IN p_property_id BIGINT,
    IN p_landlord_id BIGINT,
    IN p_tenant_id BIGINT,
    OUT p_match_id BIGINT,
    OUT p_status VARCHAR(50)
)
BEGIN
    DECLARE v_existing_match_id BIGINT;
    DECLARE v_application_exists BOOLEAN;
    DECLARE v_property_available BOOLEAN;
    DECLARE v_current_matches INT;
    DECLARE v_max_matches INT;
    DECLARE v_tenant_blocked BOOLEAN;
    DECLARE v_landlord_blocked BOOLEAN;
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_match_id = NULL;
        SET p_status = 'ERROR';
    END;
    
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
        -- Check if tenant is blocked by landlord
        SELECT EXISTS(
            SELECT 1 FROM blocked_users 
            WHERE blocker_id = p_landlord_id AND blocked_id = p_tenant_id
        ) INTO v_tenant_blocked;
        
        IF v_tenant_blocked THEN
            SET p_match_id = NULL;
            SET p_status = 'TENANT_BLOCKED';
            COMMIT;
        ELSE
            -- Check if landlord is blocked by tenant
            SELECT EXISTS(
                SELECT 1 FROM blocked_users 
                WHERE blocker_id = p_tenant_id AND blocked_id = p_landlord_id
            ) INTO v_landlord_blocked;
            
            IF v_landlord_blocked THEN
                SET p_match_id = NULL;
                SET p_status = 'LANDLORD_BLOCKED';
                COMMIT;
            ELSE
                -- Check if tenant has applied
                SELECT EXISTS(
                    SELECT 1 FROM property_applications 
                    WHERE property_id = p_property_id 
                      AND tenant_id = p_tenant_id 
                      AND (is_deleted IS NULL OR is_deleted = FALSE)
                ) INTO v_application_exists;
                
                IF NOT v_application_exists THEN
                    SET p_match_id = NULL;
                    SET p_status = 'NO_APPLICATION';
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
                        COMMIT;
                    ELSEIF v_current_matches >= v_max_matches THEN
                        SET p_match_id = NULL;
                        SET p_status = 'MAX_MATCHES_REACHED';
                        COMMIT;
                    ELSE
                        -- Create match
                        INSERT INTO swipe_matches (property_id, landlord_id, tenant_id, match_status, expires_at)
                        VALUES (p_property_id, p_landlord_id, p_tenant_id, 'ACTIVE', DATE_ADD(NOW(), INTERVAL 30 DAY));
                        
                        SET p_match_id = LAST_INSERT_ID();
                        
                        -- Update property match count atomically
                        UPDATE properties 
                        SET current_matches = current_matches + 1 
                        WHERE id = p_property_id;
                        
                        -- Update application status
                        UPDATE property_applications 
                        SET status = 'MATCHED', 
                            matched_at = NOW(),
                            match_id = p_match_id
                        WHERE property_id = p_property_id 
                          AND tenant_id = p_tenant_id
                          AND (is_deleted IS NULL OR is_deleted = FALSE);
                        
                        -- Create conversation linked to match
                        INSERT INTO conversations (user1_id, user2_id, match_id)
                        VALUES (p_landlord_id, p_tenant_id, p_match_id);
                        
                        SET p_status = 'SUCCESS';
                        COMMIT;
                    END IF;
                END IF;
            END IF;
        END IF;
    END IF;
END //

DELIMITER ;
