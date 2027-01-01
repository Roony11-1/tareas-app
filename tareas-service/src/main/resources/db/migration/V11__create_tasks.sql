CREATE TABLE tasks
(
    id BLOB NOT NULL PRIMARY KEY,
    project_id BLOB NOT NULL,
    epic_id BLOB,
    parent_task_id BLOB,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    start_date DATE,
    due_date DATE,
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    deleted_at BIGINT,
    CONSTRAINT fk_tasks_project FOREIGN KEY (project_id) REFERENCES projects (id),
    CONSTRAINT fk_tasks_epic FOREIGN KEY (epic_id) REFERENCES epics (id),
    CONSTRAINT fk_tasks_parent FOREIGN KEY (parent_task_id) REFERENCES tasks (id)
);

CREATE INDEX idx_tasks_project_id
    ON tasks (project_id);

CREATE INDEX idx_tasks_epic_id
    ON tasks (epic_id);

CREATE INDEX idx_tasks_parent_task_id
    ON tasks (parent_task_id);

CREATE TABLE task_assignees
(
    task_id BLOB NOT NULL,
    user_id BLOB NOT NULL,
    assigned_at BIGINT NOT NULL,
    PRIMARY KEY (task_id, user_id),
    CONSTRAINT fk_task_assignees_task FOREIGN KEY (task_id) REFERENCES tasks (id) ON DELETE CASCADE,
    CONSTRAINT fk_task_assignees_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_task_assignees_user_id
    ON task_assignees (user_id);
