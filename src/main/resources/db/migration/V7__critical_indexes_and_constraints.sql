-- ============================================================
-- CRITICAL DATABASE FIXES - Indexes and Constraints
-- ============================================================

-- NOTE: Removed duplicate soft delete columns (V6 already added them to users)
-- NOTE: Removed duplicate unique constraint on swipe_actions (V1 already has uk_swipe_actions_unique)

-- 1. FIX: Add unique constraint on property_applications to prevent duplicate applications
ALTER TABLE property_applications 
ADD CONSTRAINT uk_property_applications_unique 
UNIQUE (property_id, tenant_id);

-- 3. FIX: Add index on messages for chat pagination
CREATE INDEX IF NOT EXISTS idx_messages_conversation_time 
ON messages(conversation_id, created_at DESC);

-- 4. FIX: Add composite index on properties for landlord queries
CREATE INDEX IF NOT EXISTS idx_properties_landlord_status 
ON properties(landlord_id, is_available, listing_status);

-- 5. FIX: Add index on conversations for user lookups
CREATE INDEX IF NOT EXISTS idx_conversations_user1 
ON conversations(user1_id);

CREATE INDEX IF NOT EXISTS idx_conversations_user2 
ON conversations(user2_id);

-- 6. FIX: Add composite index on conversations for pair lookups
CREATE INDEX IF NOT EXISTS idx_conversations_users 
ON conversations(user1_id, user2_id);

-- 7. FIX: Add index on swipe_actions for landlord queries
CREATE INDEX IF NOT EXISTS idx_swipe_actions_landlord 
ON swipe_actions(landlord_id, created_at DESC);

-- 8. FIX: Add index on swipe_actions for tenant queries
CREATE INDEX IF NOT EXISTS idx_swipe_actions_tenant 
ON swipe_actions(tenant_id, created_at DESC);

-- 9. FIX: Add index on property_applications for tenant queries
CREATE INDEX IF NOT EXISTS idx_property_applications_tenant 
ON property_applications(tenant_id, status, applied_at DESC);

-- 10. FIX: Add index on property_applications for property queries
CREATE INDEX IF NOT EXISTS idx_property_applications_property 
ON property_applications(property_id, status, applied_at DESC);

-- 11. FIX: Add index on swipe_matches for landlord queries
CREATE INDEX IF NOT EXISTS idx_swipe_matches_landlord 
ON swipe_matches(landlord_id, match_status);

-- 12. FIX: Add index on swipe_matches for tenant queries
CREATE INDEX IF NOT EXISTS idx_swipe_matches_tenant 
ON swipe_matches(tenant_id, match_status);

-- 13. FIX: Add index on notification_logs for user queries
CREATE INDEX IF NOT EXISTS idx_notification_logs_user 
ON notification_logs(user_id, created_at DESC);

-- 14. FIX: Add index on tenant_profiles for user lookup
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_user 
ON tenant_profiles(user_id);

-- 15. FIX: Add index on landlord_profiles for user lookup
CREATE INDEX IF NOT EXISTS idx_landlord_profiles_user 
ON landlord_profiles(user_id);

-- 16. FIX: Add index on social_profiles for user lookup
CREATE INDEX IF NOT EXISTS idx_social_profiles_user 
ON social_profiles(user_id);

-- 16b. FIX: Add unique constraint on social_profiles (user_id, platform)
ALTER TABLE social_profiles
ADD CONSTRAINT uk_social_profile_user_platform UNIQUE (user_id, platform);

-- 17. FIX: Add index on property_locations for property lookup
CREATE INDEX IF NOT EXISTS idx_property_locations_property 
ON property_locations(property_id);

-- 18. FIX: Add index on tenant_preferred_locations for tenant lookup
CREATE INDEX IF NOT EXISTS idx_tenant_preferred_locations_tenant 
ON tenant_preferred_locations(tenant_id);

-- 19. FIX: Add application_deadline column to properties
ALTER TABLE properties 
ADD COLUMN IF NOT EXISTS application_deadline DATE 
COMMENT 'Deadline for tenant applications. Auto-calculated based on created_at + configurable days';

-- 20. FIX: Remove duplicate soft delete on users (already done in V1 and V6)

-- 21. FIX: Add conversation.last_message_at for sorting
ALTER TABLE conversations
ADD COLUMN IF NOT EXISTS last_message_at TIMESTAMP NULL;

CREATE INDEX IF NOT EXISTS idx_conversations_last_message
ON conversations(last_message_at DESC);

-- 22. FIX: Add composite index for property search
CREATE INDEX IF NOT EXISTS idx_properties_search
ON properties(is_available, listing_status, is_deleted, rent_amount, created_at DESC);

-- 23. FIX: Add index for location hierarchy
CREATE INDEX IF NOT EXISTS idx_locations_hierarchy
ON locations(parent_id, is_active);
