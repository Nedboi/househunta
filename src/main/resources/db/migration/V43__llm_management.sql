-- ============================================================
-- V43: Central LLM management & AI agent configuration
-- ============================================================

CREATE TABLE IF NOT EXISTS llm_provider_configurations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    provider_type VARCHAR(30) NOT NULL,
    api_key_encrypted VARCHAR(1000),
    api_base_url VARCHAR(500),
    model_identifier VARCHAR(200),
    max_tokens INT DEFAULT 1024,
    temperature DOUBLE DEFAULT 0.7,
    timeout_ms INT DEFAULT 30000,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_llm_provider_type (provider_type)
);

CREATE TABLE IF NOT EXISTS ai_agent_configurations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description VARCHAR(500),
    purpose VARCHAR(200),
    system_instructions TEXT,
    temperature DOUBLE DEFAULT 0.7,
    max_tokens INT DEFAULT 1024,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    primary_provider_id BIGINT,
    model_identifier VARCHAR(200),
    fallback_provider_id BIGINT,
    fallback_model VARCHAR(200),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS llm_usage_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    agent_id BIGINT,
    provider_id BIGINT,
    model VARCHAR(200),
    prompt_tokens INT,
    completion_tokens INT,
    latency_ms BIGINT,
    success BOOLEAN,
    fallback BOOLEAN DEFAULT FALSE,
    error VARCHAR(1000),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_llm_usage_provider (provider_id),
    KEY idx_llm_usage_agent (agent_id),
    KEY idx_llm_usage_created (created_at)
);

CREATE TABLE IF NOT EXISTS llm_configuration_audits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    action VARCHAR(60),
    detail VARCHAR(1000),
    actor BIGINT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_llm_audit_created (created_at)
);

