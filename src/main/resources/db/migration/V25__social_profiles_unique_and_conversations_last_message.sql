-- ============================================================
-- MEDIUM FIXES: Social profiles unique constraint + conversations last_message_at
-- MEDIUM-1: Add unique constraint on social_profiles(user_id, platform)
-- MEDIUM-2: Add last_message_at column to conversations
-- ============================================================

-- MEDIUM-1: Add unique constraint on social_profiles to prevent duplicate social links
-- First, remove any existing duplicates (keep the most recent one)
DELETE sp1 FROM social_profiles sp1
INNER JOIN social_profiles sp2
WHERE sp1.user_id = sp2.user_id
  AND sp1.platform = sp2.platform
  AND sp1.id < sp2.id;

-- Now add the unique constraint (drop first in case it already exists)
ALTER TABLE social_profiles DROP INDEX IF EXISTS uk_social_profile_user_platform;
ALTER TABLE social_profiles
ADD CONSTRAINT uk_social_profile_user_platform UNIQUE (user_id, platform);

-- MEDIUM-2: Add last_message_at column to conversations for sorting
ALTER TABLE conversations
ADD COLUMN IF NOT EXISTS last_message_at DATETIME NULL AFTER updated_at;

-- CREATE INDEX IF NOT EXISTS for sorting conversations by last message
CREATE INDEX IF NOT EXISTS idx_conversations_last_message ON conversations(last_message_at DESC);

-- Initialize last_message_at from existing messages
UPDATE conversations c
SET last_message_at = (
    SELECT MAX(m.created_at)
    FROM messages m
    WHERE m.conversation_id = c.id
)
WHERE last_message_at IS NULL;

-- Add trigger to auto-update last_message_at when new message is inserted
DELIMITER $$

CREATE TRIGGER trg_update_conversation_last_message
AFTER INSERT ON messages
FOR EACH ROW
BEGIN
    UPDATE conversations
    SET last_message_at = NEW.created_at,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.conversation_id;
END$$

DELIMITER ;
