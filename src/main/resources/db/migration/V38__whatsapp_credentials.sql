-- ============================================================
-- V38: Admin-managed WhatsApp Cloud credentials
-- ============================================================
CREATE TABLE whatsapp_credentials (
    id BIGINT NOT NULL AUTO_INCREMENT,
    whatsapp_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    access_token VARCHAR(512),
    phone_number_id VARCHAR(100),
    business_account_id VARCHAR(100),
    verify_token VARCHAR(200),
    api_version VARCHAR(20) DEFAULT 'v18.0',
    app_secret VARCHAR(512),
    default_country_code VARCHAR(10) DEFAULT '234',
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id)
);
