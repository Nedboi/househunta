-- ============================================================
-- V47 — Groq default AI provider/model (GPT-OSS 120B)
-- Registers the Groq provider and makes its model the
-- default model in the AI registry.
-- ============================================================

-- Ensure the Groq provider row exists
INSERT INTO hh_ai_providers (name, provider_type, is_active, priority)
SELECT 'Groq', 'GROQ', TRUE, 0
WHERE NOT EXISTS (SELECT 1 FROM hh_ai_providers WHERE name = 'Groq');

-- Only one model may be default: clear any existing default flags
UPDATE hh_ai_models SET is_default = FALSE;

-- Register the GPT-OSS 120B model for the Groq provider (idempotent)
INSERT INTO hh_ai_models (provider_id, name, model_identifier, api_endpoint, is_default)
SELECT p.id, 'GPT-OSS 120B', 'gpt-oss-120b', 'https://api.groq.com/openai/v1', FALSE
FROM hh_ai_providers p
WHERE p.name = 'Groq'
  AND NOT EXISTS (SELECT 1 FROM hh_ai_models m WHERE m.provider_id = p.id AND m.model_identifier = 'gpt-oss-120b');

-- Make the Groq GPT-OSS 120B model the default
UPDATE hh_ai_models SET is_default = TRUE
WHERE model_identifier = 'gpt-oss-120b';
