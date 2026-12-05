-- ============================================================
-- A/B TESTING TABLES
-- Creates tables required by ABExperiment, ABEvent, ABVariantAssignment entities
-- ============================================================

CREATE TABLE IF NOT EXISTS ab_experiments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    experiment_id VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    start_date DATETIME NOT NULL,
    end_date DATETIME,
    traffic_percentage INT NOT NULL DEFAULT 100,
    active TINYINT(1) NOT NULL DEFAULT 1,
    variants TEXT NOT NULL,
    target_roles VARCHAR(255),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    INDEX idx_ab_experiments_active (active),
    INDEX idx_ab_experiments_experiment_id (experiment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ab_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    experiment_id VARCHAR(255) NOT NULL,
    variant VARCHAR(255) NOT NULL,
    event_name VARCHAR(255) NOT NULL,
    metadata TEXT,
    timestamp DATETIME NOT NULL,
    INDEX idx_ab_events_user_experiment (user_id, experiment_id),
    INDEX idx_ab_events_experiment_event (experiment_id, event_name),
    INDEX idx_ab_events_timestamp (timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ab_variant_assignments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    experiment_id VARCHAR(255) NOT NULL,
    variant VARCHAR(255) NOT NULL,
    assigned_at DATETIME NOT NULL,
    UNIQUE KEY uk_ab_assignment_user_experiment (user_id, experiment_id),
    INDEX idx_ab_assignment_experiment (experiment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
