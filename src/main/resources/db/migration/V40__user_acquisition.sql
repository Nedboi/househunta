-- ============================================================
-- V40: User Acquisition Agent (reuses shared acquisition infra)
-- ============================================================

CREATE TABLE IF NOT EXISTS tenant_prospects (
    id BIGINT NOT NULL AUTO_INCREMENT,
    public_username VARCHAR(150),
    display_name VARCHAR(200),
    source_platform VARCHAR(50),
    source_video_url VARCHAR(500),
    source_comment_id VARCHAR(120),
    comment_text TEXT,
    discovery_date DATE,
    city VARCHAR(30),
    neighbourhood VARCHAR(150),
    property_type VARCHAR(80),
    bedrooms INT,
    budget DECIMAL(14,2),
    rental_timeframe VARCHAR(60),
    urgency VARCHAR(40),
    intent_category VARCHAR(20),
    confidence INT,
    reason TEXT,
    review_status VARCHAR(20) DEFAULT 'PENDING',
    lead_score INT,
    campaign_id BIGINT,
    outreach_permission BOOLEAN NOT NULL DEFAULT FALSE,
    data_retention_expiry DATE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_prospect_platform_comment (source_platform, source_comment_id),
    KEY idx_prospect_city (city),
    KEY idx_prospect_neighbourhood (neighbourhood),
    KEY idx_prospect_intent (intent_category),
    KEY idx_prospect_review (review_status)
);

CREATE TABLE IF NOT EXISTS tenant_prospect_activities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    prospect_id BIGINT NOT NULL,
    type VARCHAR(60),
    note TEXT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_prospect_activity_prospect (prospect_id),
    CONSTRAINT fk_prospect_activity FOREIGN KEY (prospect_id) REFERENCES tenant_prospects (id)
);

CREATE TABLE IF NOT EXISTS tenant_prospect_exports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_type VARCHAR(60),
    file_path VARCHAR(500),
    row_count INT,
    created_by BIGINT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id)
);

-- ---------------- Seed campaigns ----------------
INSERT INTO acquisition_campaigns (name, city, utm_source, utm_medium, utm_campaign, landing_page_url, is_active, created_at) VALUES
('Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',TRUE,NOW()),
('Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',TRUE,NOW()),
('Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',TRUE,NOW()),
('Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',TRUE,NOW()),
('Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',TRUE,NOW()),
('One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',TRUE,NOW()),
('Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',TRUE,NOW()),
('Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',TRUE,NOW()),
('Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',TRUE,NOW());

-- ---------------- Seed Abuja neighbourhoods ----------------
INSERT IGNORE INTO acquisition_neighbourhoods (name, city, lga, aliases, is_active, created_at, updated_at) VALUES
('Gwarinpa','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Lugbe','ABUJA','Kuje',NULL,TRUE,NOW(),NOW()),
('Kubwa','ABUJA','Bwari',NULL,TRUE,NOW(),NOW()),
('Wuse','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Maitama','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Jabi','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Lokogoma','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Apo','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Life Camp','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Asokoro','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Dutse','ABUJA','AMAC',NULL,TRUE,NOW(),NOW()),
('Kado','ABUJA','AMAC',NULL,TRUE,NOW(),NOW());

-- ---------------- Seed Port Harcourt neighbourhoods ----------------
INSERT IGNORE INTO acquisition_neighbourhoods (name, city, lga, aliases, is_active, created_at, updated_at) VALUES
('GRA','PORT_HARCOURT','Port Harcourt City',NULL,TRUE,NOW(),NOW()),
('Rumuola','PORT_HARCOURT','Port Harcourt City',NULL,TRUE,NOW(),NOW()),
('Rumuokoro','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Woji','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Peter Odili Road','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Elelenwo','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Choba','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Eliozu','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW()),
('Ada George','PORT_HARCOURT','Obio/Akpor',NULL,TRUE,NOW(),NOW());


