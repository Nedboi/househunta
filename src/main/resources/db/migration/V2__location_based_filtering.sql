-- Location-Based Filtering Engine - Database Schema
-- This script creates the necessary tables for location-based property filtering

-- ==================== LOCATIONS TABLE ====================
CREATE TABLE IF NOT EXISTS locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL DEFAULT 'Nigeria',
    parent_id BIGINT NULL,
    latitude DOUBLE,
    longitude DOUBLE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_location_parent FOREIGN KEY (parent_id) REFERENCES locations(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX IF NOT EXISTS idx_location_parent ON locations(parent_id);
CREATE INDEX IF NOT EXISTS idx_location_city ON locations(city);
CREATE INDEX IF NOT EXISTS idx_location_state ON locations(state);
CREATE INDEX IF NOT EXISTS idx_location_active ON locations(is_active);

-- ==================== PROPERTY_LOCATIONS TABLE (Many-to-Many) ====================
CREATE TABLE IF NOT EXISTS property_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    property_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_property_location_property FOREIGN KEY (property_id) REFERENCES properties(id) ON DELETE CASCADE,
    CONSTRAINT fk_property_location_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE,
    CONSTRAINT uk_property_location UNIQUE (property_id, location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX IF NOT EXISTS idx_property_location_property ON property_locations(property_id);
CREATE INDEX IF NOT EXISTS idx_property_location_location ON property_locations(location_id);

-- ==================== TENANT_PREFERRED_LOCATIONS TABLE ====================
CREATE TABLE IF NOT EXISTS tenant_preferred_locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tenant_location_tenant FOREIGN KEY (tenant_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_tenant_location_location FOREIGN KEY (location_id) REFERENCES locations(id) ON DELETE CASCADE,
    CONSTRAINT uk_tenant_location UNIQUE (tenant_id, location_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX IF NOT EXISTS idx_tenant_location_tenant ON tenant_preferred_locations(tenant_id);
CREATE INDEX IF NOT EXISTS idx_tenant_location_location ON tenant_preferred_locations(location_id);

-- ==================== SEED DATA - SAMPLE LOCATIONS (Nigeria) ====================
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('Lagos', 'Lagos', 'Lagos', 'Nigeria', NULL),
('Abuja', 'Abuja', 'FCT', 'Nigeria', NULL),
('Ibadan', 'Ibadan', 'Oyo', 'Nigeria', NULL),
('Port Harcourt', 'Port Harcourt', 'Rivers', 'Nigeria', NULL),
('Benin City', 'Benin City', 'Edo', 'Nigeria', NULL);

-- Get the Lagos ID for child locations
SET @lagos_id = (SELECT id FROM locations WHERE name = 'Lagos' AND city = 'Lagos' LIMIT 1);

-- Add child locations for Lagos
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('Lekki', 'Lekki', 'Lagos', 'Nigeria', @lagos_id),
('Ikoyi', 'Ikoyi', 'Lagos', 'Nigeria', @lagos_id),
('Victoria Island', 'Victoria Island', 'Lagos', 'Nigeria', @lagos_id),
('Yaba', 'Yaba', 'Lagos', 'Nigeria', @lagos_id),
('Ikeja', 'Ikeja', 'Lagos', 'Nigeria', @lagos_id),
('Surulere', 'Surulere', 'Lagos', 'Nigeria', @lagos_id),
('Apapa', 'Apapa', 'Lagos', 'Nigeria', @lagos_id),
('Ojuelegba', 'Ojuelegba', 'Lagos', 'Nigeria', @lagos_id),
('Mushin', 'Mushin', 'Lagos', 'Nigeria', @lagos_id),
(' Oshodi', 'Oshodi', 'Lagos', 'Nigeria', @lagos_id);

-- Get the Lekki ID for phase locations
SET @lekki_id = (SELECT id FROM locations WHERE name = 'Lekki' AND city = 'Lekki' LIMIT 1);

-- Add Lekki Phase locations
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('Lekki Phase 1', 'Lekki', 'Lagos', 'Nigeria', @lekki_id),
('Lekki Phase 2', 'Lekki', 'Lagos', 'Nigeria', @lekki_id),
('Lekki Peninsula', 'Lekki', 'Lagos', 'Nigeria', @lekki_id);

-- Add child locations for Abuja
SET @abuja_id = (SELECT id FROM locations WHERE name = 'Abuja' AND city = 'Abuja' LIMIT 1);
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('Gwagwalada', 'Gwagwalada', 'FCT', 'Nigeria', @abuja_id),
('Kuje', 'Kuje', 'FCT', 'Nigeria', @abuja_id),
('Bwari', 'Bwari', 'FCT', 'Nigeria', @abuja_id),
('Asokoro', 'Asokoro', 'FCT', 'Nigeria', @abuja_id),
(' Maitama', 'Maitama', 'FCT', 'Nigeria', @abuja_id),
(' Wuse 2', 'Wuse 2', 'FCT', 'Nigeria', @abuja_id);

-- Add child locations for Ibadan
SET @ibadan_id = (SELECT id FROM locations WHERE name = 'Ibadan' AND city = 'Ibadan' LIMIT 1);
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('Bodija', 'Bodija', 'Oyo', 'Nigeria', @ibadan_id),
('Iwo Road', 'Iwo Road', 'Oyo', 'Nigeria', @ibadan_id),
(' Dugbe', 'Dugbe', 'Oyo', 'Nigeria', @ibadan_id),
('Ring Road', 'Ring Road', 'Oyo', 'Nigeria', @ibadan_id);

-- Add child locations for Port Harcourt
SET @ph_id = (SELECT id FROM locations WHERE name = 'Port Harcourt' AND city = 'Port Harcourt' LIMIT 1);
INSERT INTO locations (name, city, state, country, parent_id) VALUES 
('GRA', 'GRA', 'Rivers', 'Nigeria', @ph_id),
('D-Line', 'D-Line', 'Rivers', 'Nigeria', @ph_id),
('Oil Mill', 'Oil Mill', 'Rivers', 'Nigeria', @ph_id),
('Trans Amadi', 'Trans Amadi', 'Rivers', 'Nigeria', @ph_id);

-- ==================== VERIFICATION QUERIES ====================
-- SELECT * FROM locations;
-- SELECT COUNT(*) FROM locations;
-- SELECT * FROM locations WHERE parent_id IS NOT NULL;
