-- ============================================================
-- V42: Authorised social account connections (encrypted tokens)
-- ============================================================
CREATE TABLE IF NOT EXISTS social_account_connections (
    id BIGINT NOT NULL AUTO_INCREMENT,
    provider VARCHAR(20) NOT NULL,
    display_name VARCHAR(200),
    external_account_id VARCHAR(200),
    access_token_encrypted VARCHAR(1000),
    refresh_token_encrypted VARCHAR(1000),
    token_expires_at DATETIME,
    scopes VARCHAR(1000),
    status VARCHAR(20) DEFAULT 'CONNECTED',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_social_account_provider_external (provider, external_account_id),
    KEY idx_social_account_provider (provider)
);

