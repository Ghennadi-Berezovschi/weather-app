-- Users
CREATE TABLE IF NOT EXISTS users (
                                     id            SERIAL PRIMARY KEY,
                                     login         VARCHAR(64)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
    );

-- Sessions
CREATE TABLE IF NOT EXISTS sessions (
                                        id         UUID PRIMARY KEY,
                                        user_id    INTEGER     NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL
    );
CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id);
CREATE INDEX IF NOT EXISTS idx_sessions_exp  ON sessions(expires_at);

-- Locations
CREATE TABLE IF NOT EXISTS locations (
                                         id        SERIAL  PRIMARY KEY,
                                         user_id   INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name      VARCHAR(255) NOT NULL,
    latitude  NUMERIC(9,6) NOT NULL CHECK (latitude  BETWEEN -90  AND 90),
    longitude NUMERIC(9,6) NOT NULL CHECK (longitude BETWEEN -180 AND 180)
    );
CREATE INDEX IF NOT EXISTS idx_locations_user ON locations(user_id);

-- Нужен для INSERT ... ON CONFLICT (user_id, latitude, longitude)
CREATE UNIQUE INDEX IF NOT EXISTS ux_locations_user_lat_lon
    ON locations(user_id, latitude, longitude);
