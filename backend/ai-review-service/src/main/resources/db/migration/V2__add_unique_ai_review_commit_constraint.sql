ALTER TABLE ai_reviews
ADD CONSTRAINT uq_ai_reviews_repository_pr_commit
UNIQUE (
    repository_full_name,
    pull_request_number,
    head_commit_sha
);