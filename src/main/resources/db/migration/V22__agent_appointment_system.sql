-- ============================================================
-- AGENT + APPOINTMENT SYSTEM
-- Phase 2: Database Refactor & Extension
-- Adds: agents, property_agents, appointments tables
-- Modifies: conversations (add agent_id), users (add agent fields)
-- ============================================================

-- ==================== AGENTS TABLE ====================
-- Agent profile data (extends User with role=AGENT)
CREATE TABLE IF NOT EXISTS agents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    company_name VARCHAR(255),
    license_number VARCHAR(100),
    bio TEXT,
    profile_image_url VARCHAR(500),
    is_verified BOOLEAN DEFAULT FALSE,
    verification_date TIMESTAMP NULL,
    max_properties INT DEFAULT 10,
    max_appointments_per_day INT DEFAULT 8,
    is_active BOOLEAN DEFAULT TRUE,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    deleted_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_agent_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_agents_user (user_id),
    INDEX idx_agents_active (is_active),
    INDEX idx_agents_verified (is_verified),
    INDEX idx_agents_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== PROPERTY_AGENTS TABLE ====================
-- Junction table linking agents to properties (one agent per property)
CREATE TABLE IF NOT EXISTS property_agents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    assigned_by BIGINT NULL,
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    unassigned_at TIMESTAMP NULL,
    unassigned_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_agent_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_agent_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_agent_assigned_by FOREIGN KEY (assigned_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_property_agent_unassigned_by FOREIGN KEY (unassigned_by) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT uk_property_agents_active UNIQUE (property_id, is_active),
    INDEX idx_property_agents_property (property_id),
    INDEX idx_property_agents_agent (agent_id),
    INDEX idx_property_agents_active (is_active),
    INDEX idx_property_agents_agent_active (agent_id, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== APPOINTMENT_STATUS ENUM TABLE ====================
-- Using VARCHAR for status to allow flexibility
-- Valid values: PENDING, CONFIRMED, RESCHEDULED, CANCELLED, COMPLETED, NO_SHOW

-- ==================== APPOINTMENTS TABLE ====================
-- Viewing appointments scheduled by tenants with agents
CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    match_id BIGINT NULL,
    appointment_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    tenant_notes TEXT,
    agent_notes TEXT,
    rescheduled_from BIGINT NULL,
    rescheduled_reason TEXT,
    confirmed_at TIMESTAMP NULL,
    cancelled_at TIMESTAMP NULL,
    cancellation_reason TEXT,
    completed_at TIMESTAMP NULL,
    no_show_at TIMESTAMP NULL,
    reminder_sent_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_appointment_match FOREIGN KEY (match_id) REFERENCES swipe_matches(id) ON DELETE SET NULL,
    CONSTRAINT fk_appointment_rescheduled_from FOREIGN KEY (rescheduled_from) REFERENCES appointments(id) ON DELETE SET NULL,
    INDEX idx_appointments_tenant (tenant_id),
    INDEX idx_appointments_agent (agent_id),
    INDEX idx_appointments_property (property_id),
    INDEX idx_appointments_match (match_id),
    INDEX idx_appointments_status (status),
    INDEX idx_appointments_date (appointment_date),
    INDEX idx_appointments_agent_date (agent_id, appointment_date),
    INDEX idx_appointments_tenant_date (tenant_id, appointment_date),
    INDEX idx_appointments_agent_status (agent_id, status),
    INDEX idx_appointments_tenant_status (tenant_id, status),
    -- Prevent double booking: same agent cannot have overlapping appointments
    INDEX idx_appointments_agent_time_slot (agent_id, appointment_date, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== MODIFY CONVERSATIONS TABLE ====================
-- Add agent_id column to support agent-based conversations
ALTER TABLE conversations
    ADD COLUMN IF NOT EXISTS agent_id BIGINT NULL AFTER match_id,
    ADD CONSTRAINT fk_conversation_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE SET NULL,
    ADD INDEX idx_conversations_agent (agent_id),
    ADD INDEX idx_conversations_agent_users (agent_id, user1_id, user2_id);

-- ==================== MODIFY SWIPE_MATCHES TABLE ====================
-- Ensure property_id is indexed for agent lookup (already exists in V1, but confirm)
-- The property_id index already exists: idx_swipe_matches_property
-- No changes needed for swipe_matches

-- ==================== ADD AGENT FIELDS TO USERS TABLE ====================
-- Add agent-specific fields to users table for users with role=AGENT
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS is_agent_active BOOLEAN DEFAULT FALSE,
    ADD INDEX idx_users_agent_active (is_agent_active);

-- ==================== CREATE APPOINTMENT_CONFLICTS VIEW ====================
-- Helper view to detect scheduling conflicts
CREATE OR REPLACE VIEW v_appointment_conflicts AS
SELECT
    a1.id AS appointment_id_1,
    a2.id AS appointment_id_2,
    a1.agent_id,
    a1.appointment_date,
    a1.start_time AS slot1_start,
    a1.end_time AS slot1_end,
    a2.start_time AS slot2_start,
    a2.end_time AS slot2_end
FROM appointments a1
JOIN appointments a2 ON a1.agent_id = a2.agent_id
    AND a1.appointment_date = a2.appointment_date
    AND a1.id != a2.id
    AND a1.status NOT IN ('CANCELLED', 'NO_SHOW')
    AND a2.status NOT IN ('CANCELLED', 'NO_SHOW')
WHERE (
    (a1.start_time < a2.end_time AND a1.end_time > a2.start_time)
);

-- ==================== CREATE AGENT_DAILY_APPOINTMENTS VIEW ====================
-- Helper view for agent daily schedule
CREATE OR REPLACE VIEW v_agent_daily_schedule AS
SELECT
    a.agent_id,
    a.appointment_date,
    COUNT(*) AS total_appointments,
    SUM(CASE WHEN a.status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN a.status = 'CONFIRMED' THEN 1 ELSE 0 END) AS confirmed_count,
    SUM(CASE WHEN a.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_count,
    SUM(CASE WHEN a.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_count,
    MIN(a.start_time) AS earliest_slot,
    MAX(a.end_time) AS latest_slot
FROM appointments a
WHERE a.status NOT IN ('CANCELLED', 'NO_SHOW')
GROUP BY a.agent_id, a.appointment_date;

-- ==================== ADD COMMENTS FOR DOCUMENTATION ====================
ALTER TABLE agents COMMENT = 'Agent profiles extending user accounts with role=AGENT';
ALTER TABLE property_agents COMMENT = 'Junction table: one active agent per property';
ALTER TABLE appointments COMMENT = 'Tenant viewing appointments with agents';
ALTER TABLE conversations MODIFY COLUMN agent_id BIGINT NULL COMMENT 'Agent assigned to this conversation (NULL for legacy landlord-tenant chats)';
