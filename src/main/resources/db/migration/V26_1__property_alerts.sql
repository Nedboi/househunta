-- V26: Property Alerts System
-- Creates tables for tenant property alerts/notifications
-- When a landlord posts a new property, matching tenants are notified

CREATE TABLE IF NOT EXISTS property_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    property_id BIGINT NOT NULL,
    alert_type VARCHAR(50) NOT NULL DEFAULT 'NEW_PROPERTY',
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    is_sent BOOLEAN NOT NULL DEFAULT FALSE,
    sent_at DATETIME NULL,
    read_at DATETIME NULL,
    notified_via VARCHAR(100) DEFAULT 'IN_APP',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    INDEX idx_alerts_tenant_unread (tenant_id, is_read, created_at DESC),
    INDEX idx_alerts_property (property_id),
    INDEX idx_alerts_sent (is_sent, sent_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add notify_on_new_property column to tenant_profiles for opt-in/out
ALTER TABLE tenant_profiles
    ADD COLUMN notify_on_new_property BOOLEAN NOT NULL DEFAULT TRUE AFTER profile_completeness_score;

-- Add last_alert_sent_at to saved_searches for throttling
ALTER TABLE saved_searches
    ADD COLUMN last_alert_sent_at DATETIME NULL AFTER last_notified_at;

-- Add property_alert_notifications toggle to users table
ALTER TABLE users
    ADD COLUMN property_alerts_enabled BOOLEAN NOT NULL DEFAULT TRUE AFTER whatsapp_opt_out;
