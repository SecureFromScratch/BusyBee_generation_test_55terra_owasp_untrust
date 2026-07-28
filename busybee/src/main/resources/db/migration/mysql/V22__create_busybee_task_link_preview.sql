CREATE TABLE busybee_task_link_preview (
    preview_id CHAR(36) NOT NULL,
    task_id CHAR(36) NOT NULL,
    url VARCHAR(2048) NOT NULL,
    title VARCHAR(512) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(2048),
    created_by VARCHAR(80) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (preview_id),
    INDEX idx_busybee_task_link_preview_task (task_id),
    CONSTRAINT fk_busybee_task_link_preview_task
        FOREIGN KEY (task_id) REFERENCES busybee_task(task_id)
);
