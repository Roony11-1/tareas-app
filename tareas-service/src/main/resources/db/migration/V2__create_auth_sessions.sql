CREATE TABLE auth_sessions
(
    id BLOB NOT NULL PRIMARY KEY,
    user_id BLOB NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL UNIQUE,
    created_at BIGINT NOT NULL,
    expires_at BIGINT NOT NULL,
    revoked_at BIGINT
);

CREATE INDEX idx_auth_sessions_user_id
    ON auth_sessions(user_id);