-- Group viewing / pool viewing scheduling system
-- Creates the viewing_sessions and viewing_registrations tables
-- (also created by Hibernate ddl-auto=update in the dev profile; this
-- migration makes the schema explicit for prod/validate profiles).

CREATE TABLE IF NOT EXISTS viewing_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    scheduled_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    meeting_location VARCHAR(255),
    instructions TEXT,
    capacity INT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    created_by BIGINT NULL,
    cancelled_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_viewing_sessions_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_viewing_sessions_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE CASCADE,
    INDEX idx_viewing_sessions_property (property_id),
    INDEX idx_viewing_sessions_agent (agent_id),
    INDEX idx_viewing_sessions_status (status),
    INDEX idx_viewing_sessions_scheduled (scheduled_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS viewing_registrations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    viewing_session_id BIGINT NOT NULL,
    renter_id BIGINT NOT NULL,
    registration_status VARCHAR(50) NOT NULL DEFAULT 'CONFIRMED',
    attendance_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    registered_at TIMESTAMP NOT NULL,
    cancelled_at TIMESTAMP NULL,
    attendance_verified_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_viewing_registrations_session FOREIGN KEY (viewing_session_id) REFERENCES viewing_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_viewing_registrations_renter FOREIGN KEY (renter_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_viewing_registrations_session_renter UNIQUE (viewing_session_id, renter_id),
    INDEX idx_viewing_registrations_session (viewing_session_id),
    INDEX idx_viewing_registrations_renter (renter_id),
    INDEX idx_viewing_registrations_status (registration_status),
    INDEX idx_viewing_registrations_attendance (attendance_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
