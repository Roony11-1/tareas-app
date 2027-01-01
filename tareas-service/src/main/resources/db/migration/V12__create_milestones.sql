CREATE TABLE milestones
(
    id BLOB NOT NULL PRIMARY KEY,
    project_id BLOB NOT NULL,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    due_date DATE,
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    deleted_at BIGINT,
    CONSTRAINT fk_milestones_project FOREIGN KEY (project_id) REFERENCES projects (id)
);

CREATE INDEX idx_milestones_project_id
    ON milestones (project_id);
