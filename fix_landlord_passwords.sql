-- Update landlord passwords to match the new seed password "Password123!"
-- Generate BCrypt hash for "Password123!" and update all landlord users
-- If seeder already ran, we need to update existing users manually since the seeder won't re-run

UPDATE users 
SET password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE email LIKE 'landlord%@househunt.ng';