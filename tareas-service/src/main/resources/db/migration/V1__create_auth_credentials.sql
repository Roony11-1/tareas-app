CREATE TABLE auth_credentials
(
    user_id BLOB NOT NULL PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL
);