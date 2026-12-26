-- Add whatsapp_opt_out column to users table
-- This enables users to opt-out of WhatsApp notifications via STOP keyword

ALTER TABLE users ADD COLUMN IF NOT EXISTS whatsapp_opt_out BOOLEAN NOT NULL DEFAULT FALSE;

-- Add index for faster lookups when processing opt-outs
CREATE INDEX IF NOT EXISTS idx_users_whatsapp_opt_out ON users(whatsapp_opt_out);
CREATE INDEX IF NOT EXISTS idx_users_whatsapp_number_opt_out ON users(whatsapp_number, whatsapp_opt_out);
