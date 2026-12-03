CREATE TABLE github_webhook_events (
    id UUID PRIMARY KEY,
    delivery_id VARCHAR(100) NOT NULL UNIQUE,
    event_type VARCHAR(100) NOT NULL,
    action VARCHAR(100),
    repository_full_name VARCHAR(255),
    pull_request_number INTEGER,
    pull_request_title TEXT,
    pull_request_url TEXT,
    sender_login VARCHAR(255),
    source_branch VARCHAR(255),
    target_branch VARCHAR(255),
    head_commit_sha VARCHAR(100),
    payload JSONB NOT NULL,
    received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_github_webhook_events_repository
    ON github_webhook_events(repository_full_name);

CREATE INDEX idx_github_webhook_events_received_at
    ON github_webhook_events(received_at DESC);
