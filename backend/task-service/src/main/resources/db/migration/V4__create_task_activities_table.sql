CREATE TABLE task_activities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id UUID NOT NULL,
    user_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    description VARCHAR(500) NOT NULL,
    old_value VARCHAR(1000),
    new_value VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_task_activities_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_task_activities_task_id
    ON task_activities(task_id);

CREATE INDEX idx_task_activities_user_id
    ON task_activities(user_id);

CREATE INDEX idx_task_activities_created_at
    ON task_activities(created_at);