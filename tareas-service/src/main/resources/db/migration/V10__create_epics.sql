CREATE TABLE epics
(
    id BLOB NOT NULL PRIMARY KEY,
    project_id BLOB NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    deleted_at BIGINT,
    CONSTRAINT fk_epics_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE INDEX idx_epics_project_id
    ON epics (project_id);
