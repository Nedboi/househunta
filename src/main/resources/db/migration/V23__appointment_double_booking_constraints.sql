-- ============================================================
-- APPOINTMENT DOUBLE-BOOKING PREVENTION
-- Phase 7: Performance & Edge Cases
-- Adds unique constraint to prevent agent double-booking
-- ============================================================

-- Add unique constraint to prevent double-booking
-- An agent cannot have two appointments at the same date and time
-- Drop first in case it already exists (DDL not transactional in MariaDB)
ALTER TABLE appointments DROP INDEX IF EXISTS uk_appointment_agent_time_slot;
ALTER TABLE appointments
ADD CONSTRAINT uk_appointment_agent_time_slot 
UNIQUE (agent_id, appointment_date, start_time);

-- Add index for faster conflict detection queries
CREATE INDEX IF NOT EXISTS idx_appointments_agent_date_time 
ON appointments (agent_id, appointment_date, start_time, end_time);

-- Add index for agent daily appointment counting
CREATE INDEX IF NOT EXISTS idx_appointments_agent_date_status 
ON appointments (agent_id, appointment_date, status);

-- Add index for tenant rate limiting queries
CREATE INDEX IF NOT EXISTS idx_appointments_tenant_date 
ON appointments (tenant_id, appointment_date);

-- Add index for tenant pending appointment counting
CREATE INDEX IF NOT EXISTS idx_appointments_tenant_status 
ON appointments (tenant_id, status);

-- Note: COMMENT ON CONSTRAINT is PostgreSQL-only; constraint purpose documented here instead
-- Constraint uk_appointment_agent_time_slot: Prevents double-booking of agent at same date+time

-- Create view for agent daily schedule (for conflict checking)
CREATE OR REPLACE VIEW v_agent_daily_schedule AS
SELECT 
    agent_id,
    appointment_date,
    start_time,
    end_time,
    status,
    tenant_id,
    property_id
FROM appointments
WHERE status NOT IN ('CANCELLED', 'NO_SHOW')
ORDER BY agent_id, appointment_date, start_time;

-- Create view for agent capacity checking
CREATE OR REPLACE VIEW v_agent_capacity AS
SELECT 
    a.id as agent_id,
    a.max_appointments_per_day,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status NOT IN ('CANCELLED', 'NO_SHOW') THEN 1 ELSE 0 END) as today_count,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status = 'PENDING' THEN 1 ELSE 0 END) as today_pending,
    SUM(CASE WHEN apt.appointment_date = CURRENT_DATE AND apt.status = 'CONFIRMED' THEN 1 ELSE 0 END) as today_confirmed
FROM agents a
LEFT JOIN appointments apt ON a.id = apt.agent_id
WHERE a.is_active = TRUE AND a.is_deleted = FALSE
GROUP BY a.id, a.max_appointments_per_day;

-- Create view for tenant rate limiting
CREATE OR REPLACE VIEW v_tenant_appointment_counts AS
SELECT 
    tenant_id,
    SUM(CASE WHEN appointment_date = CURRENT_DATE THEN 1 ELSE 0 END) as today_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_count,
    SUM(CASE WHEN appointment_date >= DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY) THEN 1 ELSE 0 END) as week_count
FROM appointments
WHERE status NOT IN ('CANCELLED')
GROUP BY tenant_id;
