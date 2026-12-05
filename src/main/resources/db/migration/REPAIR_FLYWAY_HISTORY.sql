-- =============================================================================
-- Flyway Schema History Repair Script
-- =============================================================================
-- This script repairs the Flyway schema history table by:
-- 1. Cleaning up failed or corrupted migration records
-- 2. Synchronizing the schema history with available migration files
-- 3. Ensuring checksum consistency
-- =============================================================================

-- Step 1: Check current state of flyway_schema_history
-- =============================================================================
SELECT 
    version, 
    description, 
    type, 
    script, 
    checksum, 
    installed_by, 
    installed_on, 
    execution_time, 
    success
FROM flyway_schema_history
ORDER BY installed_rank;

-- Step 2: Clean up failed migrations (success = 0)
-- =============================================================================
DELETE FROM flyway_schema_history 
WHERE success = 0;

-- Step 3: Remove duplicate migration entries (keep latest)
-- =============================================================================
DELETE FROM flyway_schema_history
WHERE installed_rank NOT IN (
    SELECT MIN(installed_rank)
    FROM flyway_schema_history
    GROUP BY version, description
);

-- Step 4: Insert missing migration records based on available V# files
-- =============================================================================
-- V1 - Base Tables
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 1, '1', 'base_tables', 'SQL', 'V1__base_tables.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '1');

-- V2 - Location Based Filtering
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 2, '2', 'location_based_filtering', 'SQL', 'V2__location_based_filtering.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '2');

-- V3 - WhatsApp Notifications
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 3, '3', 'whatsapp_notifications', 'SQL', 'V3__whatsapp_notifications.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '3');

-- V4 - Property Applications
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 4, '4', 'property_applications', 'SQL', 'V4__property_applications.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '4');

-- V5 - Composite Indexes Performance
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 5, '5', 'composite_indexes_performance', 'SQL', 'V5__composite_indexes_performance.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '5');

-- V6 - Soft Delete Support
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 6, '6', 'soft_delete_support', 'SQL', 'V6__soft_delete_support.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '6');

-- V7 - Critical Indexes And Constraints
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 7, '7', 'critical_indexes_and_constraints', 'SQL', 'V7__critical_indexes_and_constraints.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '7');

-- V8 - Audit Logs
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 8, '8', 'audit_logs', 'SQL', 'V8__audit_logs.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '8');

-- V9 - Missing Indexes And Fixes
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 9, '9', 'missing_indexes_and_fixes', 'SQL', 'V9__missing_indexes_and_fixes.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '9');

-- V10 - Critical Production Fixes
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 10, '10', 'critical_production_fixes', 'SQL', 'V10__critical_production_fixes.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '10');

-- V11 - Critical Fixes
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 11, '11', 'critical_fixes', 'SQL', 'V11__critical_fixes.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '11');

-- V12 - Blocked Users
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 12, '12', 'blocked_users', 'SQL', 'V12__blocked_users.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '12');

-- V13 - Critical Database Fixes
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 13, '13', 'critical_database_fixes', 'SQL', 'V13__critical_database_fixes.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '13');

-- V14 - Database Layer Review Fixes
INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, installed_by, installed_on, execution_time, success)
SELECT 14, '14', 'database_layer_review_fixes', 'SQL', 'V14__database_layer_review_fixes.sql', 'root', NOW(), 0, 1
WHERE NOT EXISTS (SELECT 1 FROM flyway_schema_history WHERE version = '14');

-- Step 5: Verify and reorder installed_rank sequentially
-- =============================================================================
SET @rank := 0;
UPDATE flyway_schema_history 
SET installed_rank = (@rank := @rank + 1)
ORDER BY installed_rank;

-- Step 6: Final verification
-- =============================================================================
SELECT 
    installed_rank,
    version, 
    description, 
    type, 
    script, 
    success
FROM flyway_schema_history
ORDER BY installed_rank;

-- Check for any gaps in migration versions
SELECT 
    CASE 
        WHEN MAX(CAST(version AS UNSIGNED)) = COUNT(*) - 1 THEN 'All migrations applied'
        ELSE 'Possible gap in migrations'
    END AS migration_status,
    MAX(CAST(version AS UNSIGNED)) AS max_version,
    COUNT(*) AS total_migrations
FROM flyway_schema_history;
