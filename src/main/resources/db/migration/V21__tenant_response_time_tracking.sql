-- Add response time tracking fields to tenant_profiles
-- This enables tracking average response time for scoring

ALTER TABLE tenant_profiles ADD COLUMN IF NOT EXISTS avg_response_time_hours DECIMAL(10,2) DEFAULT NULL;
ALTER TABLE tenant_profiles ADD COLUMN IF NOT EXISTS total_responses INT DEFAULT 0;
ALTER TABLE tenant_profiles ADD COLUMN IF NOT EXISTS last_response_at DATETIME DEFAULT NULL;

-- Add index for faster scoring queries
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_avg_response_time ON tenant_profiles(avg_response_time_hours);
CREATE INDEX IF NOT EXISTS idx_tenant_profiles_response_tracking ON tenant_profiles(total_responses, last_response_at);

-- Create table to track individual response times for calculating averages
CREATE TABLE IF NOT EXISTS tenant_response_times (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    message_id BIGINT NOT NULL,
    response_time_hours DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (tenant_id) REFERENCES tenant_profiles(id) ON DELETE CASCADE,
    FOREIGN KEY (landlord_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (message_id) REFERENCES messages(id) ON DELETE CASCADE,
    
    INDEX idx_response_times_tenant (tenant_id),
    INDEX idx_response_times_created (created_at)
);

-- Create scheduled job to update average response times (run daily)
-- This will be handled by a Spring @Scheduled task instead
