-- V1__init_schema.sql
-- This is a placeholder migration to initialize Flyway.
-- The actual business entities will be added in Phase 1.

CREATE TABLE IF NOT EXISTS system_config (
    id SERIAL PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO system_config (config_key, config_value) VALUES ('PHASE_0_COMPLETED', 'TRUE') ON CONFLICT DO NOTHING;
