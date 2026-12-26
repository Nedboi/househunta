-- ============================================================
-- MISSING INDEXES AND PERFORMANCE FIXES
-- ============================================================

-- 1.1 MISSING: Composite index for swipe matches lookup
-- This index covers the checkAndCreateMatch() query pattern
CREATE INDEX IF NOT EXISTS idx_swipe_matches_property_landlord_tenant 
ON swipe_matches(property_id, landlord_id, tenant_id);

-- 1.2 MISSING: Index for application status queries by landlord
-- This covers landlord queries filtering by status
CREATE INDEX IF NOT EXISTS idx_applications_landlord_status 
ON property_applications(property_id, status, is_deleted);

-- Additional performance indexes for common query patterns
CREATE INDEX IF NOT EXISTS idx_swipe_actions_property_landlord 
ON swipe_actions(property_id, landlord_id);

CREATE INDEX IF NOT EXISTS idx_property_applications_status_created 
ON property_applications(status, applied_at DESC);
