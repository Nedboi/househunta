-- ============================================================
-- V37: Central WhatsApp Notification Engine
-- ============================================================

CREATE TABLE IF NOT EXISTS whatsapp_contacts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    whatsapp_number VARCHAR(20),
    whatsapp_verified BOOLEAN NOT NULL DEFAULT FALSE,
    whatsapp_notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    whatsapp_consent_date DATETIME,
    whatsapp_consent_status VARCHAR(20) DEFAULT 'PENDING',
    preferred_notification_channel VARCHAR(20) DEFAULT 'WHATSAPP',
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wa_contacts_user (user_id),
    CONSTRAINT fk_wa_contacts_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS whatsapp_notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id VARCHAR(80),
    recipient_user_id BIGINT,
    recipient_phone VARCHAR(20),
    notification_type VARCHAR(40),
    template_name VARCHAR(100),
    message_parameters JSON,
    related_property_id BIGINT,
    related_match_id BIGINT,
    related_inspection_id BIGINT,
    whatsapp_message_id VARCHAR(100),
    delivery_status VARCHAR(20) DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    last_error VARCHAR(1000),
    created_at DATETIME NOT NULL,
    sent_at DATETIME,
    delivered_at DATETIME,
    read_at DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wa_notif_event (event_id),
    KEY idx_wa_notif_recipient (recipient_user_id),
    KEY idx_wa_notif_status (delivery_status),
    KEY idx_wa_notif_type (notification_type),
    KEY idx_wa_notif_msgid (whatsapp_message_id),
    CONSTRAINT fk_wa_notif_user FOREIGN KEY (recipient_user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS whatsapp_message_templates (
    id BIGINT NOT NULL AUTO_INCREMENT,
    template_key VARCHAR(100) NOT NULL,
    template_name VARCHAR(150),
    language VARCHAR(10) DEFAULT 'en',
    category VARCHAR(30) DEFAULT 'UTILITY',
    body TEXT NOT NULL,
    variables JSON,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wa_template_key_lang (template_key, language)
);

CREATE TABLE IF NOT EXISTS whatsapp_webhook_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id VARCHAR(120),
    event_type VARCHAR(40),
    payload JSON,
    processed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wa_webhook_event (event_id)
);

CREATE TABLE IF NOT EXISTS user_notification_preferences (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    whatsapp_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    new_match BOOLEAN NOT NULL DEFAULT TRUE,
    new_enquiry BOOLEAN NOT NULL DEFAULT TRUE,
    new_message BOOLEAN NOT NULL DEFAULT TRUE,
    inspection BOOLEAN NOT NULL DEFAULT TRUE,
    property_recommendation BOOLEAN NOT NULL DEFAULT FALSE,
    account_security BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_notif_pref_user (user_id),
    CONSTRAINT fk_notif_pref_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS whatsapp_notification_queue (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id VARCHAR(80),
    recipient_user_id BIGINT,
    notification_type VARCHAR(40),
    template_name VARCHAR(100),
    message_parameters JSON,
    related_property_id BIGINT,
    related_match_id BIGINT,
    related_inspection_id BIGINT,
    status VARCHAR(20) DEFAULT 'PENDING',
    retry_count INT DEFAULT 0,
    last_error VARCHAR(1000),
    available_at DATETIME,
    created_at DATETIME NOT NULL,
    sent_at DATETIME,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wa_queue_event (event_id),
    KEY idx_wa_queue_status (status, available_at),
    CONSTRAINT fk_wa_queue_user FOREIGN KEY (recipient_user_id) REFERENCES users (id)
);

