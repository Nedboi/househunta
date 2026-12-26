-- ============================================================
-- V39: Housing Acquisition Agent (shared acquisition infrastructure)
-- ============================================================

CREATE TABLE IF NOT EXISTS acquisition_neighbourhoods (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    city VARCHAR(30) NOT NULL,
    lga VARCHAR(120),
    aliases JSON,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_acq_neighbourhood_name_city (name, city)
);

CREATE TABLE IF NOT EXISTS acquisition_keywords (
    id BIGINT NOT NULL AUTO_INCREMENT,
    phrase VARCHAR(200) NOT NULL,
    category VARCHAR(30) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_acq_keyword_phrase (phrase)
);

CREATE TABLE IF NOT EXISTS acquisition_campaigns (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    city VARCHAR(30),
    utm_source VARCHAR(100),
    utm_medium VARCHAR(100),
    utm_campaign VARCHAR(150),
    landing_page_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS acquisition_agent_activity_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    level VARCHAR(20) DEFAULT 'INFO',
    message TEXT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_acq_log_created (created_at)
);

CREATE TABLE IF NOT EXISTS housing_advertisers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    public_username VARCHAR(150),
    display_name VARCHAR(200),
    business_name VARCHAR(200),
    advertiser_type VARCHAR(30) DEFAULT 'UNKNOWN',
    source_platform VARCHAR(50),
    source_url VARCHAR(500),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_housing_advertiser_username (public_username)
);

CREATE TABLE IF NOT EXISTS housing_advertiser_business_contacts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    advertiser_id BIGINT NOT NULL,
    contact_type VARCHAR(40),
    contact_value VARCHAR(300),
    source_url VARCHAR(500),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_housing_contact_advertiser (advertiser_id),
    CONSTRAINT fk_housing_contact_advertiser FOREIGN KEY (advertiser_id) REFERENCES housing_advertisers (id)
);

CREATE TABLE IF NOT EXISTS housing_property_leads (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_title VARCHAR(300),
    property_description TEXT,
    neighbourhood VARCHAR(150),
    city VARCHAR(30),
    lga VARCHAR(120),
    property_type VARCHAR(80),
    bedrooms INT,
    bathrooms INT,
    asking_rent DECIMAL(14,2),
    payment_frequency VARCHAR(40),
    agency_fee DECIMAL(14,2),
    caution_fee DECIMAL(14,2),
    other_charges VARCHAR(300),
    advertisement_url VARCHAR(500) NOT NULL,
    publication_date DATE,
    discovery_date DATE,
    source_platform VARCHAR(50),
    advertiser_id BIGINT,
    ai_category VARCHAR(30),
    ai_confidence INT,
    ai_reason TEXT,
    duplicate_status VARCHAR(20) DEFAULT 'UNIQUE',
    verification_status VARCHAR(20) DEFAULT 'PENDING',
    date_verified BOOLEAN,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_housing_lead_url (advertisement_url),
    KEY idx_housing_lead_neighbourhood (neighbourhood),
    KEY idx_housing_lead_lga (lga),
    KEY idx_housing_lead_category (ai_category),
    KEY idx_housing_lead_verification (verification_status),
    KEY idx_housing_lead_discovery (discovery_date)
);

CREATE TABLE IF NOT EXISTS housing_source_records (
    id BIGINT NOT NULL AUTO_INCREMENT,
    lead_id BIGINT NOT NULL,
    field_name VARCHAR(80),
    source_url VARCHAR(500),
    raw_value VARCHAR(1000),
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_housing_source_lead (lead_id),
    CONSTRAINT fk_housing_source_lead FOREIGN KEY (lead_id) REFERENCES housing_property_leads (id)
);

CREATE TABLE IF NOT EXISTS housing_verifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    lead_id BIGINT NOT NULL,
    status VARCHAR(20),
    note TEXT,
    reviewed_by BIGINT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_housing_verification_lead (lead_id),
    CONSTRAINT fk_housing_verification_lead FOREIGN KEY (lead_id) REFERENCES housing_property_leads (id)
);

CREATE TABLE IF NOT EXISTS housing_export_reports (
    id BIGINT NOT NULL AUTO_INCREMENT,
    report_type VARCHAR(60),
    file_path VARCHAR(500),
    row_count INT,
    created_by BIGINT,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS housing_discovery_jobs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150),
    status VARCHAR(20) DEFAULT 'PENDING',
    search_window_days INT DEFAULT 30,
    max_results_per_source INT DEFAULT 50,
    max_queries INT DEFAULT 100,
    processed INT DEFAULT 0,
    created_count INT DEFAULT 0,
    failed_count INT DEFAULT 0,
    message VARCHAR(1000),
    started_at DATETIME,
    finished_at DATETIME,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_housing_job_status (status)
);

-- ---------------- Seed Lagos neighbourhoods ----------------
INSERT IGNORE INTO acquisition_neighbourhoods (name, city, lga, aliases, is_active, created_at, updated_at) VALUES
('Surulere','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Aguda','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ijesha','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ojuelegba','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Yaba','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ebute Metta','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Jibowu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Fadeyi','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Mushin','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ilupeju','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Anthony','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Maryland','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ikeja','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Oregun','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ogba','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Agege','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ogudu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ojota','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ketu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Mile 12','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Magodo','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Gbagada','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Bariga','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Somolu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Akoka','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Onipanu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ifako','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Abule Egba','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ipaja','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ayobo','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Alimosho','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Egbeda','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Idimu','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Isolo','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Okota','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Festac','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Amuwo Odofin','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Satellite Town','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ajao Estate','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ejigbo','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ikotun','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Iyana Ipaja','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Iyana Iba','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Ojo','LAGOS','Lagos Mainland',NULL,TRUE,NOW(),NOW()),
('Victoria Island','LAGOS','Lagos Island / Eti-Osa','["VI"]',TRUE,NOW(),NOW()),
('Ikoyi','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Lekki Phase 1','LAGOS','Lagos Island / Eti-Osa','["Lekki 1"]',TRUE,NOW(),NOW()),
('Lekki Phase 2','LAGOS','Lagos Island / Eti-Osa','["Lekki 2"]',TRUE,NOW(),NOW()),
('Ajah','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Sangotedo','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Chevron','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('VGC','LAGOS','Lagos Island / Eti-Osa','["Victoria Garden City"]',TRUE,NOW(),NOW()),
('Ikate','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Osapa London','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Agungi','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Orchid Road','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Jakande','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Oniru','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Eko Atlantic','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Banana Island','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Epe','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Ibeju Lekki','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Badore','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Addo Road','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Abraham Adesanya','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Ogombo','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Awoyaya','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Lakowe','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW()),
('Ikota','LAGOS','Lagos Island / Eti-Osa',NULL,TRUE,NOW(),NOW());

-- ---------------- Seed rental-intent keywords ----------------
INSERT IGNORE INTO acquisition_keywords (phrase, category, is_active, created_at) VALUES
('Looking for a house','RENTAL_INTENT',TRUE,NOW()),
('Looking for an apartment','RENTAL_INTENT',TRUE,NOW()),
('Looking for accommodation','RENTAL_INTENT',TRUE,NOW()),
('Need accommodation','RENTAL_INTENT',TRUE,NOW()),
('Need a room','RENTAL_INTENT',TRUE,NOW()),
('Looking for self contain','RENTAL_INTENT',TRUE,NOW()),
('Looking for a flat','RENTAL_INTENT',TRUE,NOW()),
('House wanted','RENTAL_INTENT',TRUE,NOW()),
('Apartment wanted','RENTAL_INTENT',TRUE,NOW()),
('Accommodation needed','RENTAL_INTENT',TRUE,NOW()),
('Need a place to rent','RENTAL_INTENT',TRUE,NOW()),
('Searching for an apartment','RENTAL_INTENT',TRUE,NOW()),
('Who has a house for rent','RENTAL_INTENT',TRUE,NOW()),
('Any available apartment','RENTAL_INTENT',TRUE,NOW()),
('House hunting','RENTAL_INTENT',TRUE,NOW()),
('Need a mini flat','RENTAL_INTENT',TRUE,NOW()),
('Looking for a room and parlour','RENTAL_INTENT',TRUE,NOW());

