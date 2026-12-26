-- Composite Indexes for Performance Optimization
-- This migration adds critical composite indexes for filtering queries
-- Applied to: swipe_actions, property_applications
-- NOTE: tenant_profiles and messages indexes already exist in V1

-- ==================== SWIPE_ACTIONS UNIQUE CONSTRAINT ====================

-- Add unique constraint to prevent duplicate swipes (race condition fix)
-- This ensures only one swipe action per landlord-tenant-property-direction combination
ALTER TABLE swipe_actions 
    ADD CONSTRAINT uk_swipe_landlord_tenant_property_direction 
    UNIQUE (landlord_id, tenant_id, property_id, swipe_direction);

-- Index for swipe deduplication queries (faster lookup)
CREATE INDEX IF NOT EXISTS idx_swipe_actions_landlord_property 
    ON swipe_actions (landlord_id, property_id);

-- ==================== PROPERTY_APPLICATIONS INDEXES ====================

-- Index for tenant's applications query
CREATE INDEX IF NOT EXISTS idx_property_applications_tenant_id 
    ON property_applications (tenant_id);

-- Composite index for property status queries
CREATE INDEX IF NOT EXISTS idx_property_applications_property_status 
    ON property_applications (property_id, status);

-- ==================== LOCATIONS INDEXES ====================

-- Composite index for active location queries
CREATE INDEX IF NOT EXISTS idx_locations_active_state_city 
    ON locations (is_active, state, city);

-- ==================== SWIPE_MATCHES INDEXES ====================

-- Index for match lookup queries
CREATE INDEX IF NOT EXISTS idx_swipe_matches_status 
    ON swipe_matches (match_status);

-- Index for conversation queries
CREATE INDEX IF NOT EXISTS idx_swipe_matches_landlord_tenant 
    ON swipe_matches (landlord_id, tenant_id);
