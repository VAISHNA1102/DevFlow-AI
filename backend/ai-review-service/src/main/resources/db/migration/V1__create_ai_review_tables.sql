CREATE TABLE ai_reviews (
    id UUID PRIMARY KEY,
    repository_full_name VARCHAR(255) NOT NULL,
    pull_request_number INTEGER NOT NULL,
    pull_request_title TEXT,
    pull_request_url TEXT,
    head_commit_sha VARCHAR(100) NOT NULL,
    base_commit_sha VARCHAR(100),
    source_branch VARCHAR(255),
    target_branch VARCHAR(255),

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'FAILED')),

    provider VARCHAR(50),
    model VARCHAR(100),
    summary TEXT,
    error_message TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ
);

CREATE INDEX idx_ai_reviews_repository_pr
    ON ai_reviews(repository_full_name, pull_request_number);

CREATE INDEX idx_ai_reviews_head_commit
    ON ai_reviews(head_commit_sha);

CREATE INDEX idx_ai_reviews_status
    ON ai_reviews(status);


CREATE TABLE ai_review_findings (
    id UUID PRIMARY KEY,
    review_id UUID NOT NULL,

    file_path TEXT NOT NULL,
    line_start INTEGER,
    line_end INTEGER,

    severity VARCHAR(20) NOT NULL
        CHECK (severity IN ('CRITICAL', 'HIGH', 'MEDIUM', 'LOW', 'INFO')),

    category VARCHAR(30) NOT NULL
        CHECK (category IN ('BUG', 'SECURITY', 'PERFORMANCE', 'QUALITY', 'MAINTAINABILITY')),

    title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    suggestion TEXT,
    code_snippet TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ai_review_findings_review
        FOREIGN KEY (review_id)
        REFERENCES ai_reviews(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_ai_review_finding_lines
        CHECK (
            (line_start IS NULL OR line_start > 0)
            AND (line_end IS NULL OR line_end > 0)
            AND (
                line_start IS NULL
                OR line_end IS NULL
                OR line_end >= line_start
            )
        )
);

CREATE INDEX idx_ai_review_findings_review
    ON ai_review_findings(review_id);

CREATE INDEX idx_ai_review_findings_severity
    ON ai_review_findings(severity);