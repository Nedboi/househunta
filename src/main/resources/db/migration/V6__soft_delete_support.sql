-- Soft Delete Support Migration
-- Adds is_deleted, deleted_at, deleted_by columns for audit and data recovery
-- NOTE: Users table already has these columns from V1, so only adding to other tables

-- ==================== TENANT_PROFILES SOFT DELETE ====================
ALTER TABLE tenant_profiles 
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL,
    ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;

CREATE INDEX IF NOT EXISTS idx_tenant_profiles_deleted ON tenant_profiles(is_deleted);

-- ==================== LANDLORD_PROFILES SOFT DELETE ====================
ALTER TABLE landlord_profiles 
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL,
    ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;

CREATE INDEX IF NOT EXISTS idx_landlord_profiles_deleted ON landlord_profiles(is_deleted);

-- ==================== PROPERTIES SOFT DELETE ====================
ALTER TABLE properties 
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL,
    ADD COLUMN IF NOT EXISTS deleted_by BIGINT NULL;

CREATE INDEX IF NOT EXISTS idx_properties_deleted ON properties(is_deleted);

-- ==================== PROPERTY_APPLICATIONS SOFT DELETE ====================
ALTER TABLE property_applications 
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP NULL,
    ADD COLUMN IF NOT EXISTS withdrawn_at TIMESTAMP NULL;

CREATE INDEX IF NOT EXISTS idx_property_applications_deleted ON property_applications(is_deleted);
