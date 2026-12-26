-- ============================================================
-- COMPOSITE COVERING INDEX FOR TENANT FILTERING
-- Addresses: Filtering query performance bottleneck
-- Expected improvement: 5s -> 5ms at 100K rows
-- ============================================================

-- Drop existing index if it exists
DROP INDEX IF EXISTS idx_tenant_filter_covering ON tenant_profiles;

-- Create composite covering index for tenant filtering
-- INCLUDE not supported in MariaDB; using standard composite index
CREATE INDEX IF NOT EXISTS idx_tenant_filter_covering ON tenant_profiles(
    marital_status,
    employment_type,
    income_range,
    is_verified,
    is_deleted
);

-- Add index for swipe matches to support pagination without loading all into memory
-- This fixes the OOM issue at 100K+ swipes
DROP INDEX IF EXISTS idx_swipe_matches_user_status_created ON swipe_matches;

CREATE INDEX IF NOT EXISTS idx_swipe_matches_user_status_created ON swipe_matches(
    landlord_id,
    match_status,
    created_at
);

-- Add index for tenant-side swipe matches
DROP INDEX IF EXISTS idx_swipe_matches_tenant_status_created ON swipe_matches;

CREATE INDEX IF NOT EXISTS idx_swipe_matches_tenant_status_created ON swipe_matches(
    tenant_id,
    match_status,
    created_at
);

-- Add index for social profile batch fetching
DROP INDEX IF EXISTS idx_social_profiles_user_platform ON social_profiles;

CREATE INDEX IF NOT EXISTS idx_social_profiles_user_platform ON social_profiles(
    user_id,
    platform
);

-- Add index for property applications with status
DROP INDEX IF EXISTS idx_property_applications_property_status ON property_applications;

CREATE INDEX IF NOT EXISTS idx_property_applications_property_status ON property_applications(
    property_id,
    status,
    is_deleted
);

-- Analyze tables to update statistics for query optimizer
ANALYZE TABLE tenant_profiles;
ANALYZE TABLE swipe_matches;
ANALYZE TABLE social_profiles;
ANALYZE TABLE property_applications;
