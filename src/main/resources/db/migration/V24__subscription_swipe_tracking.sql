-- ============================================================
-- SUBSCRIPTION & SWIPE TRACKING - Monetization Layer
-- Implements subscription-based swipe limitation (7 free likes)
-- ============================================================

-- ==================== SUBSCRIPTIONS TABLE ====================
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    plan_type VARCHAR(50) NOT NULL DEFAULT 'FREE',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    start_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    end_date TIMESTAMP NULL,
    payment_reference VARCHAR(255),
    amount_paid DECIMAL(10, 2) DEFAULT 0.00,
    currency VARCHAR(10) DEFAULT 'USD',
    auto_renew BOOLEAN DEFAULT FALSE,
    cancelled_at TIMESTAMP NULL,
    cancellation_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_subscription_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_subscriptions_user (user_id),
    INDEX idx_subscriptions_status (status),
    INDEX idx_subscriptions_plan (plan_type),
    INDEX idx_subscriptions_end_date (end_date),
    INDEX idx_subscriptions_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SWIPE_TRACKING TABLE ====================
CREATE TABLE IF NOT EXISTS swipe_tracking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    total_swipes INT DEFAULT 0,
    positive_swipes INT DEFAULT 0,
    negative_swipes INT DEFAULT 0,
    last_swipe_at TIMESTAMP NULL,
    last_reset_at TIMESTAMP NULL,
    free_swipes_used INT DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_swipe_tracking_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_swipe_tracking_user (user_id),
    INDEX idx_swipe_tracking_user (user_id),
    INDEX idx_swipe_tracking_positive (positive_swipes)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== SUBSCRIPTION_PLANS TABLE (Reference Data) ====================
CREATE TABLE IF NOT EXISTS subscription_plans (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plan_code VARCHAR(50) NOT NULL UNIQUE,
    plan_name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'USD',
    duration_days INT NOT NULL,
    max_swipes INT DEFAULT -1, -- -1 means unlimited
    features JSON,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_plans_code (plan_code),
    INDEX idx_plans_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==================== INSERT DEFAULT PLANS ====================
INSERT INTO subscription_plans (plan_code, plan_name, description, price, currency, duration_days, max_swipes, features) VALUES
('FREE', 'Free Plan', 'Basic access with limited swipes', 0.00, 'USD', 30, 7, '{"swipes": 7, "features": ["basic_matching"]}'),
('BASIC', 'Basic Plan', 'Unlimited swipes for 30 days', 9.99, 'USD', 30, -1, '{"swipes": -1, "features": ["unlimited_swipes", "priority_visibility"]}'),
('PREMIUM', 'Premium Plan', 'Unlimited swipes with premium features', 19.99, 'USD', 30, -1, '{"swipes": -1, "features": ["unlimited_swipes", "priority_visibility", "advanced_filters", "read_receipts"]}');

-- ==================== ADD INDEX FOR PERFORMANCE ====================
-- Index for quick subscription status checks
CREATE INDEX IF NOT EXISTS idx_subscriptions_active_check ON subscriptions(user_id, status, end_date);

-- Index for swipe limit enforcement
CREATE INDEX IF NOT EXISTS idx_swipe_tracking_limit ON swipe_tracking(user_id, free_swipes_used);
