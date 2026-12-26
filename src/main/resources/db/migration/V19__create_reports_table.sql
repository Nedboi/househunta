-- Create reports table for user property/user reports
-- Critical: No abuse reporting mechanism existed

CREATE TABLE IF NOT EXISTS reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    reporter_id BIGINT NOT NULL,
    reported_property_id BIGINT NULL,
    reported_user_id BIGINT NULL,
    reason VARCHAR(255) NOT NULL,
    details TEXT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    admin_notes TEXT NULL,
    resolved_by BIGINT NULL,
    resolved_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign keys
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES users(id),
    CONSTRAINT fk_report_property FOREIGN KEY (reported_property_id) REFERENCES properties(id),
    CONSTRAINT fk_reported_user FOREIGN KEY (reported_user_id) REFERENCES users(id),
    CONSTRAINT fk_report_resolved_by FOREIGN KEY (resolved_by) REFERENCES users(id),
    
    -- Ensure at least one target is specified
    CONSTRAINT chk_report_target CHECK (reported_property_id IS NOT NULL OR reported_user_id IS NOT NULL)
);

-- Indexes for efficient querying
CREATE INDEX IF NOT EXISTS idx_reports_status ON reports(status);
CREATE INDEX IF NOT EXISTS idx_reports_reporter ON reports(reporter_id);
CREATE INDEX IF NOT EXISTS idx_reports_property ON reports(reported_property_id);
CREATE INDEX IF NOT EXISTS idx_reports_user ON reports(reported_user_id);
CREATE INDEX IF NOT EXISTS idx_reports_created ON reports(created_at);

-- Unique constraint to prevent duplicate reports from same user
-- (MariaDB treats NULLs as distinct in UNIQUE indexes, so WHERE IS NOT NULL is not needed)
CREATE UNIQUE INDEX IF NOT EXISTS idx_reports_unique_property 
    ON reports(reporter_id, reported_property_id);

CREATE UNIQUE INDEX IF NOT EXISTS idx_reports_unique_user 
    ON reports(reporter_id, reported_user_id);
