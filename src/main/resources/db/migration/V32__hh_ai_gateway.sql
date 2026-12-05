-- ============================================================
-- V32 — HouseHunta AI Gateway (HH AI Gateway)
-- Model registry, task routing, fallback, usage, health, prompts
-- ============================================================

-- ==================== AI MODELS (registry) ====================
CREATE TABLE IF NOT EXISTS hh_ai_models (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    model_identifier VARCHAR(200) NOT NULL,
    api_endpoint VARCHAR(500),
    description TEXT,
    context_window INT,
    max_output_tokens INT,
    input_price_per_1m DECIMAL(12,6),
    output_price_per_1m DECIMAL(12,6),
    is_free BOOLEAN DEFAULT FALSE,
    supports_vision BOOLEAN DEFAULT FALSE,
    supports_reasoning BOOLEAN DEFAULT FALSE,
    supports_tools BOOLEAN DEFAULT FALSE,
    supports_structured_output BOOLEAN DEFAULT FALSE,
    supports_streaming BOOLEAN DEFAULT FALSE,
    supports_embeddings BOOLEAN DEFAULT FALSE,
    is_available BOOLEAN DEFAULT TRUE,
    is_default BOOLEAN DEFAULT FALSE,
    last_successful_test TIMESTAMP NULL,
    average_response_time_ms INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_models_provider FOREIGN KEY (provider_id) REFERENCES hh_ai_providers(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ai_models_provider_identifier (provider_id, model_identifier),
    INDEX idx_ai_models_available (is_available, is_default),
    INDEX idx_ai_models_provider (provider_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI MODEL CAPABILITIES ====================
CREATE TABLE IF NOT EXISTS hh_ai_model_capabilities (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_id BIGINT NOT NULL,
    capability VARCHAR(100) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_model_capabilities_model FOREIGN KEY (model_id) REFERENCES hh_ai_models(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ai_model_capabilities (model_id, capability),
    INDEX idx_ai_model_capabilities_capability (capability, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI TASK ROUTES ====================
CREATE TABLE IF NOT EXISTS hh_ai_task_routes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_key VARCHAR(100) NOT NULL UNIQUE,
    task_name VARCHAR(200) NOT NULL,
    description TEXT,
    primary_provider_id BIGINT,
    primary_model_id BIGINT,
    secondary_provider_id BIGINT,
    secondary_model_id BIGINT,
    fallback_model_id BIGINT,
    max_tokens INT,
    temperature DECIMAL(4,2),
    timeout_seconds INT DEFAULT 60,
    max_retries INT DEFAULT 2,
    preferred_response_format ENUM('text','json','structured') DEFAULT 'text',
    max_cost_per_task DECIMAL(12,6) DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_task_routes_primary_provider FOREIGN KEY (primary_provider_id) REFERENCES hh_ai_providers(id) ON DELETE SET NULL,
    CONSTRAINT fk_ai_task_routes_primary_model FOREIGN KEY (primary_model_id) REFERENCES hh_ai_models(id) ON DELETE SET NULL,
    CONSTRAINT fk_ai_task_routes_secondary_provider FOREIGN KEY (secondary_provider_id) REFERENCES hh_ai_providers(id) ON DELETE SET NULL,
    CONSTRAINT fk_ai_task_routes_secondary_model FOREIGN KEY (secondary_model_id) REFERENCES hh_ai_models(id) ON DELETE SET NULL,
    CONSTRAINT fk_ai_task_routes_fallback_model FOREIGN KEY (fallback_model_id) REFERENCES hh_ai_models(id) ON DELETE SET NULL,
    INDEX idx_ai_task_routes_active (is_active, task_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI FALLBACK ROUTES ====================
CREATE TABLE IF NOT EXISTS hh_ai_fallback_routes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_key VARCHAR(100) NOT NULL,
    sequence_order INT NOT NULL DEFAULT 1,
    provider_id BIGINT NOT NULL,
    model_id BIGINT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ai_fallback_routes_provider FOREIGN KEY (provider_id) REFERENCES hh_ai_providers(id) ON DELETE CASCADE,
    CONSTRAINT fk_ai_fallback_routes_model FOREIGN KEY (model_id) REFERENCES hh_ai_models(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ai_fallback_routes_task_seq (task_key, sequence_order),
    INDEX idx_ai_fallback_routes_task (task_key, is_active, sequence_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI PROMPT VERSIONS ====================
CREATE TABLE IF NOT EXISTS hh_ai_prompt_versions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    prompt_key VARCHAR(100) NOT NULL,
    worker_name VARCHAR(100) NOT NULL,
    version VARCHAR(50) NOT NULL,
    system_prompt TEXT NOT NULL,
    user_prompt_template TEXT NOT NULL,
    output_schema_json TEXT,
    variables_json TEXT,
    is_active BOOLEAN DEFAULT FALSE,
    is_draft BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activated_at TIMESTAMP NULL,
    description VARCHAR(500),
    CONSTRAINT uk_ai_prompt_versions_worker_version UNIQUE (worker_name, version),
    INDEX idx_ai_prompt_versions_worker (worker_name, is_active),
    INDEX idx_ai_prompt_versions_key (prompt_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI REQUESTS ====================
CREATE TABLE IF NOT EXISTS hh_ai_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(100) NOT NULL UNIQUE,
    task_key VARCHAR(100),
    worker_name VARCHAR(100),
    provider_name VARCHAR(100),
    model_identifier VARCHAR(200),
    system_prompt TEXT,
    user_prompt TEXT,
    response_content TEXT,
    response_format VARCHAR(50),
    input_tokens INT,
    output_tokens INT,
    estimated_cost DECIMAL(12,6),
    duration_ms BIGINT,
    status ENUM('SUCCESS','FAILED','FALLBACK_USED') DEFAULT 'SUCCESS',
    error_message TEXT,
    fallback_chain JSON,
    request_metadata JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ai_requests_request_id (request_id),
    INDEX idx_ai_requests_task (task_key),
    INDEX idx_ai_requests_provider_model (provider_name, model_identifier),
    INDEX idx_ai_requests_created (created_at DESC),
    INDEX idx_ai_requests_status (status, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI USAGE LOGS ====================
CREATE TABLE IF NOT EXISTS hh_ai_usage_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    request_id VARCHAR(100) NOT NULL,
    provider_name VARCHAR(100),
    model_identifier VARCHAR(200),
    task_key VARCHAR(100),
    worker_name VARCHAR(100),
    input_tokens INT DEFAULT 0,
    output_tokens INT DEFAULT 0,
    estimated_cost DECIMAL(12,6) DEFAULT 0,
    duration_ms BIGINT,
    status ENUM('SUCCESS','FAILED','FALLBACK_USED') DEFAULT 'SUCCESS',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_usage_logs_request (request_id),
    INDEX idx_usage_logs_provider_model (provider_name, model_identifier),
    INDEX idx_usage_logs_task (task_key),
    INDEX idx_usage_logs_created (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI MODEL HEALTH ====================
CREATE TABLE IF NOT EXISTS hh_ai_model_health (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_id BIGINT NOT NULL,
    provider_name VARCHAR(100),
    model_identifier VARCHAR(200),
    status ENUM('HEALTHY','DEGRADED','UNAVAILABLE','UNKNOWN') DEFAULT 'UNKNOWN',
    is_reachable BOOLEAN DEFAULT FALSE,
    average_latency_ms INT,
    last_successful_request TIMESTAMP NULL,
    last_error TIMESTAMP NULL,
    recent_error_count INT DEFAULT 0,
    rate_limited BOOLEAN DEFAULT FALSE,
    rate_limit_reset TIMESTAMP NULL,
    checked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    check_source VARCHAR(100),
    error_message TEXT,
    CONSTRAINT fk_ai_model_health_model FOREIGN KEY (model_id) REFERENCES hh_ai_models(id) ON DELETE CASCADE,
    INDEX idx_ai_model_health_status (status, checked_at DESC),
    INDEX idx_ai_model_health_model_id (model_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI USAGE LIMITS ====================
CREATE TABLE IF NOT EXISTS hh_ai_usage_limits (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    scope_type ENUM('GLOBAL','DAILY','MONTHLY','PER_MODEL','PER_WORKER','PER_PROVIDER') NOT NULL,
    scope_key VARCHAR(200) NOT NULL,
    daily_token_limit BIGINT,
    monthly_token_limit BIGINT,
    max_spend_decimal DECIMAL(12,6),
    max_spend_currency VARCHAR(10) DEFAULT 'USD',
    current_spend_decimal DECIMAL(12,6) DEFAULT 0,
    alert_threshold_percent INT DEFAULT 80,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ai_usage_limits_scope (scope_type, scope_key),
    INDEX idx_ai_usage_limits_active (is_active, scope_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== AI GATEWAY SETTINGS ====================
CREATE TABLE IF NOT EXISTS hh_ai_gateway_settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value TEXT,
    setting_type VARCHAR(50) DEFAULT 'STRING',
    description TEXT,
    is_encrypted BOOLEAN DEFAULT FALSE,
    category VARCHAR(50) DEFAULT 'gateway',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ai_gateway_settings_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Default gateway settings
INSERT IGNORE INTO hh_ai_gateway_settings (setting_key, setting_value, description, category) VALUES
    ('gateway_enabled', 'true', 'Enable/disable the HH AI Gateway', 'gateway'),
    ('health_check_interval_seconds', '300', 'Interval between model health checks', 'monitoring'),
    ('health_check_timeout_seconds', '15', 'Timeout for health check requests', 'monitoring'),
    ('default_max_tokens', '4000', 'Default max output tokens', 'defaults'),
    ('default_temperature', '0.3', 'Default temperature', 'defaults'),
    ('default_timeout_seconds', '60', 'Default request timeout seconds', 'defaults'),
    ('default_max_retries', '2', 'Default max retries', 'defaults'),
    ('circuit_breaker_failure_threshold', '5', 'Consecutive failures before circuit opens', 'resilience'),
    ('circuit_breaker_reset_seconds', '300', 'Seconds before attempting circuit reset', 'resilience'),
    ('enable_cost_tracking', 'true', 'Enable estimated cost tracking', 'cost'),
    ('enable_usage_alerts', 'true', 'Enable usage limit alerts', 'cost');
