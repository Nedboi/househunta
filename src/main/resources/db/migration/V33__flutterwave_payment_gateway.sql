-- ============================================================
-- V33 — Flutterwave Payment Gateway & Subscription Packages
-- Payment gateway config, subscription packages, swipe limit config
-- ============================================================

-- ==================== PAYMENT GATEWAY CONFIG ====================
CREATE TABLE IF NOT EXISTS hh_payment_gateway_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider VARCHAR(50) NOT NULL DEFAULT 'flutterwave',
    secret_key_encrypted TEXT NOT NULL,
    public_key_encrypted TEXT,
    encryption_key_encrypted TEXT,
    is_active BOOLEAN DEFAULT FALSE,
    is_test_mode BOOLEAN DEFAULT TRUE,
    webhook_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    CONSTRAINT uk_hh_payment_gateway_provider UNIQUE (provider),
    INDEX idx_hh_payment_gateway_active (is_active, provider)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SUBSCRIPTION PACKAGES ====================
CREATE TABLE IF NOT EXISTS hh_subscription_packages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    plan_type ENUM('FREE','BASIC','PREMIUM') NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(10) DEFAULT 'USD',
    duration_days INT NOT NULL DEFAULT 30,
    swipe_limit INT DEFAULT NULL,
    features_json JSON,
    is_active BOOLEAN DEFAULT TRUE,
    is_default BOOLEAN DEFAULT FALSE,
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_hh_subscription_packages_active (is_active, plan_type),
    INDEX idx_hh_subscription_packages_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SWIPE LIMIT CONFIG ====================
CREATE TABLE IF NOT EXISTS hh_swipe_limit_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value INT NOT NULL DEFAULT 7,
    description VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_hh_swipe_limit_config_key (config_key, is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== PAYMENT TRANSACTIONS ====================
CREATE TABLE IF NOT EXISTS hh_payment_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    package_id BIGINT,
    flutterwave_ref VARCHAR(200),
    tx_ref VARCHAR(200) NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    status ENUM('PENDING','SUCCESSFUL','FAILED','CANCELLED') DEFAULT 'PENDING',
    payment_date TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_hh_payment_transactions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_hh_payment_transactions_package FOREIGN KEY (package_id) REFERENCES hh_subscription_packages(id) ON DELETE SET NULL,
    INDEX idx_hh_payment_transactions_user (user_id),
    INDEX idx_hh_payment_transactions_tx_ref (tx_ref),
    INDEX idx_hh_payment_transactions_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Default swipe limit config
INSERT IGNORE INTO hh_swipe_limit_config (config_key, config_value, description, is_active) VALUES
    ('free_swipe_limit', 7, 'Number of free swipes before subscription page pops up', TRUE);

-- Default subscription packages
INSERT IGNORE INTO hh_subscription_packages (name, plan_type, description, price, currency, duration_days, swipe_limit, features_json, is_active, is_default, sort_order) VALUES
    ('Free Plan', 'FREE', '7 free likes included', 0.00, 'USD', 365, 7, '["7_free_swipes","basic_matching"]', TRUE, TRUE, 1),
    ('Basic Plan', 'BASIC', 'Unlimited swipes for 30 days', 9.99, 'USD', 30, NULL, '["unlimited_swipes","priority_visibility"]', TRUE, FALSE, 2),
    ('Premium Plan', 'PREMIUM', 'Unlimited swipes with premium features', 19.99, 'USD', 30, NULL, '["unlimited_swipes","priority_visibility","advanced_filters","read_receipts"]', TRUE, FALSE, 3);
