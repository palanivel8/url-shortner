CREATE SEQUENCE IF NOT EXISTS global_counter
START WITH 1
INCREMENT BY 1
NO CYCLE;

CREATE TABLE IF NOT EXISTS url_data (
    id BIGINT PRIMARY KEY,
    short_url VARCHAR(7) NOT NULL UNIQUE,
    original_url TEXT NOT NULL,
    expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by TEXT NULL
);

CREATE INDEX IF NOT EXISTS idx_url_data_short_url
ON url_data(short_url);