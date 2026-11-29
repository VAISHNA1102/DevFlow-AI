ALTER TABLE tasks
DROP CONSTRAINT chk_task_status;

ALTER TABLE tasks
ADD CONSTRAINT chk_task_status
CHECK (status IN (
    'TODO',
    'IN_PROGRESS',
    'IN_REVIEW',
    'DONE',
    'DELETED'
));