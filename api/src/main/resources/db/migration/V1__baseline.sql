-- Phase 0 baseline migration

CREATE TABLE IF NOT EXISTS schema_placeholder (
    id INT PRIMARY KEY
);

INSERT INTO schema_placeholder (id) VALUES (1)
ON CONFLICT DO NOTHING;
