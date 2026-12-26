-- ============================================================
-- V48 — ensure blocked_users has the columns the BlockedUser entity expects.
-- V10/V11 created blocked_users before blocked_at/is_deleted existed, and
-- V12's CREATE TABLE IF NOT EXISTS then skipped, leaving the table without
-- blocked_at (schema validation failed). This makes it idempotent.
-- ============================================================
ALTER TABLE blocked_users ADD COLUMN IF NOT EXISTS blocked_at TIMESTAMP NULL;
ALTER TABLE blocked_users ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN DEFAULT FALSE;
CREATE INDEX IF NOT EXISTS idx_blocked_at ON blocked_users (blocked_at);
