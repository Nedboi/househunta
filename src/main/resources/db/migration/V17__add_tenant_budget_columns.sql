-- Add budget columns to tenant_profiles for tenant affordability matching (BL-01 FIX)
ALTER TABLE tenant_profiles 
ADD COLUMN IF NOT EXISTS min_budget INT NULL COMMENT 'Minimum monthly rent budget',
ADD COLUMN IF NOT EXISTS max_budget INT NULL COMMENT 'Maximum monthly rent budget',
ADD COLUMN IF NOT EXISTS move_in_date DATE NULL COMMENT 'Preferred move-in date';

-- Add index for budget filtering (MariaDB does not support partial indexes)
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_budget 
ON tenant_profiles (min_budget, max_budget);

-- Add index for move-in date filtering
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_move_in_date 
ON tenant_profiles (move_in_date);
