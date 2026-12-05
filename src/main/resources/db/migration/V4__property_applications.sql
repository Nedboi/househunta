-- Property Applications Table and Optimized Indexes
-- This migration adds the property_applications table for tracking tenant applications

-- ==================== PROPERTY_APPLICATIONS TABLE ====================
CREATE TABLE IF NOT EXISTS property_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'APPLIED',
    cover_letter TEXT,
    move_in_date DATETIME,
    lease_duration_months INT,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_application_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_application_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_application_property_tenant UNIQUE (property_id, tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== OPTIMIZED INDEXES ====================
-- Drop existing indexes if they have conflicting names
DROP INDEX IF EXISTS idx_pa_property ON property_applications;
DROP INDEX IF EXISTS idx_pa_status ON property_applications;
DROP INDEX IF EXISTS idx_pa_property_status ON property_applications;
DROP INDEX IF EXISTS idx_pa_tenant ON property_applications;
DROP INDEX IF EXISTS idx_pa_applied_at ON property_applications;

-- Index for filtering applications by property (most common query)
CREATE INDEX IF NOT EXISTS idx_pa_property ON property_applications(property_id);

-- Index for filtering by status
CREATE INDEX IF NOT EXISTS idx_pa_status ON property_applications(status);

-- Composite index for finding applied tenants for a property
CREATE INDEX IF NOT EXISTS idx_pa_property_status ON property_applications(property_id, status);

-- Index for tenant applications
CREATE INDEX IF NOT EXISTS idx_pa_tenant ON property_applications(tenant_id);

-- Index for sorting by application date
CREATE INDEX IF NOT EXISTS idx_pa_applied_at ON property_applications(applied_at DESC);

-- ==================== EXISTING TABLE INDEXES (Optional - for query optimization) ====================
-- Add missing indexes to tenant_profiles for filtering
-- CREATE INDEX IF NOT EXISTS idx_tp_income ON tenant_profiles(income_range);
-- CREATE INDEX IF NOT EXISTS idx_tp_age ON tenant_profiles(date_of_birth);
-- CREATE INDEX IF NOT EXISTS idx_tp_verified ON tenant_profiles(is_verified);

-- Add index to social_profiles for user lookups
-- CREATE INDEX IF NOT EXISTS idx_sp_user ON social_profiles(user_id);
