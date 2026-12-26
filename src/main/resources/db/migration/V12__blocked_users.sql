-- Blocked Users table for safety feature
-- Issue #14: Add blocked_users table and API
-- Allows users to block each other for safety

CREATE TABLE IF NOT EXISTS blocked_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    reason VARCHAR(500),
    blocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    
    -- Prevent duplicate blocks
    UNIQUE KEY uk_blocker_blocked (blocker_id, blocked_id),
    
    -- Foreign keys
    CONSTRAINT fk_blocked_users_blocker FOREIGN KEY (blocker_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_blocked_users_blocked FOREIGN KEY (blocked_id) REFERENCES users(id) ON DELETE CASCADE,
    
    -- Index for performance
    INDEX idx_blocker_id (blocker_id),
    INDEX idx_blocked_id (blocked_id),
    INDEX idx_blocked_at (blocked_at)
);

-- Ensure is_deleted column exists (table may have been created by a prior migration without it)
ALTER TABLE blocked_users ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE;

-- Add indexes to improve query performance for blocked user checks
CREATE INDEX IF NOT EXISTS idx_blocker_blocked_active ON blocked_users(blocker_id, blocked_id, is_deleted);
