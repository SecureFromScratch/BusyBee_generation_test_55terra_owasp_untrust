CREATE TABLE busybee_task_comment_summary (
    task_id CHAR(36) NOT NULL,
    summary TEXT NOT NULL,
    summarized_comment_count INT NOT NULL,
    summarized_latest_comment_at TIMESTAMP(6) NOT NULL,
    generated_by VARCHAR(80) NOT NULL,
    credential_source VARCHAR(32) NOT NULL,
    generated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (task_id),
    CONSTRAINT fk_busybee_task_comment_summary_task
        FOREIGN KEY (task_id) REFERENCES busybee_task(task_id)
);
