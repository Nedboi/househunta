-- ============================================================
-- CRITICAL FIX: Missing Composite Index for tenant_profiles
-- Addresses: Filter queries timeout at 10K+ tenants
-- ============================================================

-- Add index on id column for IN clause lookups
-- This optimizes the query: SELECT * FROM tenant_profiles WHERE id IN (...)
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_id ON tenant_profiles(id);

-- Add index on user_id for join with users table
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_user_id ON tenant_profiles(user_id);

-- Add index on is_deleted for soft delete filtering
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_is_deleted ON tenant_profiles(is_deleted);

-- The existing composite index for filtering queries
-- idx_tenant_filter_optimized (marital_status, employment_type, education_level, income_range, is_verified, date_of_birth)
-- This is already present in V13 migration and covers the filter pattern

-- Verify all indexes exist
SELECT 
    TABLE_NAME,
    INDEX_NAME,
    COLUMN_NAME,
    SEQ_IN_INDEX
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'tenant_profiles'
ORDER BY INDEX_NAME, SEQ_IN_INDEX;
