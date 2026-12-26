-- ============================================================
-- V49 - align hh_ai_model_health.status with the AiModelHealth entity
-- (String/varchar(20)). V32 created it as an ENUM, which failed the
-- schema validation on startup. This alters it to varchar(20).
-- ============================================================
ALTER TABLE hh_ai_model_health MODIFY COLUMN status VARCHAR(20) DEFAULT 'UNKNOWN';
