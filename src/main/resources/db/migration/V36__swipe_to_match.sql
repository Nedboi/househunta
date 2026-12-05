-- ============================================================
-- V36: Swipe-to-match rental system
-- Adds per-property matching criteria, renter likes, matches,
-- match notifications and extra renter tenancy fields.
-- ============================================================

-- Renter likes (one row per property/tenant) -----------------
CREATE TABLE property_likes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'LIKED',
    eligible BOOLEAN,
    evaluation_note VARCHAR(1000),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_property_likes_property_tenant (property_id, tenant_id),
    KEY idx_property_likes_tenant (tenant_id),
    KEY idx_property_likes_property (property_id),
    CONSTRAINT fk_property_likes_property FOREIGN KEY (property_id) REFERENCES properties (id),
    CONSTRAINT fk_property_likes_tenant FOREIGN KEY (tenant_id) REFERENCES users (id)
);

-- Property-specific matching criteria (one row per property) --
CREATE TABLE property_matching_criteria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    age_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    age_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    age_min INT,
    age_max INT,
    occupation_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    occupation_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    occupation_value VARCHAR(500),
    income_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    income_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    min_monthly_income DECIMAL(14,2),
    employment_verification_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    employment_verification_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    occupants_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    occupants_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    max_occupants INT,
    move_in_date_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    move_in_date_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    available_from DATE,
    lease_duration_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    lease_duration_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    min_lease_months INT,
    rental_references_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    rental_references_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    min_rental_references INT DEFAULT 0,
    guarantor_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    guarantor_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    pets_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    pets_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    pets_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    smoking_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    smoking_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    smoking_allowed BOOLEAN NOT NULL DEFAULT FALSE,
    other_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    other_mandatory BOOLEAN NOT NULL DEFAULT FALSE,
    other_value VARCHAR(1000),
    gender_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    gender_value VARCHAR(100),
    ethnicity_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    ethnicity_value VARCHAR(100),
    religion_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    religion_value VARCHAR(100),
    marital_status_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    marital_status_value VARCHAR(100),
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_pmc_property (property_id),
    CONSTRAINT fk_pmc_property FOREIGN KEY (property_id) REFERENCES properties (id)
);

-- Matches (unique per property/tenant) -----------------------
CREATE TABLE property_matches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    landlord_id BIGINT NOT NULL,
    tenant_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'MATCHED',
    score INT,
    evaluation_json JSON,
    matched_at DATETIME,
    responded_at DATETIME,
    declined_at DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_property_matches_property_tenant (property_id, tenant_id),
    KEY idx_property_matches_tenant (tenant_id),
    KEY idx_property_matches_landlord (landlord_id),
    CONSTRAINT fk_property_matches_property FOREIGN KEY (property_id) REFERENCES properties (id),
    CONSTRAINT fk_property_matches_landlord FOREIGN KEY (landlord_id) REFERENCES users (id),
    CONSTRAINT fk_property_matches_tenant FOREIGN KEY (tenant_id) REFERENCES users (id)
);

-- In-app match notifications --------------------------------
CREATE TABLE property_match_notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    match_id BIGINT,
    property_id BIGINT,
    type VARCHAR(40),
    message TEXT,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    KEY idx_pmn_user_read (user_id, is_read),
    KEY idx_pmn_match (match_id),
    CONSTRAINT fk_pmn_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Extra renter tenancy / voluntary profile fields -----------
ALTER TABLE tenant_profiles ADD COLUMN monthly_income DECIMAL(14,2);
ALTER TABLE tenant_profiles ADD COLUMN num_occupants INT;
ALTER TABLE tenant_profiles ADD COLUMN employment_status VARCHAR(100);
ALTER TABLE tenant_profiles ADD COLUMN preferred_move_in_date DATE;
ALTER TABLE tenant_profiles ADD COLUMN has_guarantor BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tenant_profiles ADD COLUMN has_pets BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tenant_profiles ADD COLUMN smokes BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tenant_profiles ADD COLUMN ethnicity VARCHAR(100);
ALTER TABLE tenant_profiles ADD COLUMN religion VARCHAR(100);

-- Neighbourhood / area for discovery filtering -----------------
ALTER TABLE properties ADD COLUMN neighbourhood VARCHAR(150);