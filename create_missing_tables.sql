-- Create property_applications table
CREATE TABLE IF NOT EXISTS property_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    INDEX idx_pa_property_id (property_id),
    INDEX idx_pa_tenant_id (tenant_id),
    INDEX idx_pa_landlord_id (landlord_id),
    INDEX idx_pa_status (status),
    INDEX idx_pa_created_at (created_at DESC),
    CONSTRAINT fk_pa_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_pa_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_pa_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create notification_logs table
CREATE TABLE IF NOT EXISTS notification_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(50) NOT NULL DEFAULT 'WHATSAPP',
    template_key VARCHAR(100),
    payload JSON,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nl_user_id (user_id),
    INDEX idx_nl_type (type),
    INDEX idx_nl_status (status),
    INDEX idx_nl_created_at (created_at DESC),
    CONSTRAINT fk_nl_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create swipe_queue_cache table
CREATE TABLE IF NOT EXISTS swipe_queue_cache (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    tenant_first_name VARCHAR(100),
    tenant_last_name VARCHAR(100),
    tenant_phone VARCHAR(20),
    tenant_date_of_birth DATE,
    tenant_gender VARCHAR(50),
    tenant_marital_status VARCHAR(50),
    tenant_employment_type VARCHAR(50),
    tenant_employer_name VARCHAR(255),
    tenant_income_range VARCHAR(50),
    tenant_education_level VARCHAR(50),
    tenant_is_verified BOOLEAN DEFAULT FALSE,
    tenant_profile_image_url VARCHAR(500),
    tenant_bio TEXT,
    social_profile_count INT DEFAULT 0,
    preferred_location_ids JSON,
    has_applied BOOLEAN DEFAULT FALSE,
    last_refreshed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sqc_landlord_id (landlord_id),
    INDEX idx_sqc_property_id (property_id),
    INDEX idx_sqc_tenant_id (tenant_id),
    INDEX idx_sqc_verified (tenant_is_verified),
    INDEX idx_sqc_refreshed (last_refreshed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create system_config table
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    description VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_sc_config_key (config_key),
    INDEX idx_sc_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert default system config
INSERT IGNORE INTO system_config (config_key, config_value, description) VALUES
('query.timeout.ms', '5000', 'Default query timeout in milliseconds'),
('query.timeout.critical.ms', '10000', 'Critical path query timeout in milliseconds'),
('swipe.queue.batch.size', '50', 'Number of tenants to load in swipe queue'),
('match.expiration.days', '30', 'Days before match expires'),
('max.matches.per.property', '10', 'Maximum active matches per property'),
('performance.slow_query_threshold_ms', '1000', 'Threshold in ms to log slow queries'),
('performance.enable_query_logging', 'true', 'Enable/disable query performance logging'),
('performance.log_sample_rate', '0.1', 'Sample rate for query logging (0.1 = 10%)');

-- Create query_performance_log table
CREATE TABLE IF NOT EXISTS query_performance_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    query_name VARCHAR(200) NOT NULL,
    query_hash VARCHAR(64),
    execution_time_ms INT NOT NULL,
    rows_affected INT,
    query_params JSON,
    user_id BIGINT NULL,
    session_id VARCHAR(100),
    executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_qpl_query_name (query_name, executed_at DESC),
    INDEX idx_qpl_slow (execution_time_ms DESC, executed_at DESC),
    INDEX idx_qpl_time (executed_at DESC),
    INDEX idx_qpl_user (user_id, executed_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;-- Create property_applications table
CREATE TABLE IF NOT EXISTS property_applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    INDEX idx_pa_property_id (property_id),
    INDEX idx_pa_tenant_id (tenant_id),
    INDEX idx_pa_landlord_id (landlord_id),
    INDEX idx_pa_status (status),
    INDEX idx_pa_created_at (created_at DESC),
    CONSTRAINT fk_pa_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_pa_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_pa_landlord FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create notification_logs table
CREATE TABLE IF NOT EXISTS notification_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(50) NOT NULL DEFAULT 'WHATSAPP',
    template_key VARCHAR(100),
    payload JSON,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_nl_user_id (user_id),
    INDEX idx_nl_type (type),
    INDEX idx_nl_status (status),
    INDEX idx_nl_created_at (created_at DESC),
    CONSTRAINT fk_nl_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create swipe_queue_cache table
CREATE TABLE IF NOT EXISTS swipe_queue_cache (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    landlord_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    tenant_first_name VARCHAR(100),
    tenant_last_name VARCHAR(100),
    tenant_phone VARCHAR(20),
    tenant_date_of_birth DATE,
    tenant_gender VARCHAR(50),
    tenant_marital_status VARCHAR(50),
    tenant_employment_type VARCHAR(50),
    tenant_employer_name VARCHAR(255),
    tenant_income_range VARCHAR(50),
    tenant_education_level VARCHAR(50),
    tenant_is_verified BOOLEAN DEFAULT FALSE,
    tenant_profile_image_url VARCHAR(500),
    tenant_bio TEXT,
    social_profile_count INT DEFAULT 0,
    preferred_location_ids JSON,
    has_applied BOOLEAN DEFAULT FALSE,
    last_refreshed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_sqc_landlord_id (landlord_id),
    INDEX idx_sqc_property_id (property_id),
    INDEX idx_sqc_tenant_id (tenant_id),
    INDEX idx_sqc_verified (tenant_is_verified),
    INDEX idx_sqc_refreshed (last_refreshed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create system_config table
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT NOT NULL,
    description VARCHAR(500),
