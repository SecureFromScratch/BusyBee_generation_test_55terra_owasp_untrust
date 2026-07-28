CREATE TABLE busybee_comment (
    comment_id CHAR(36) NOT NULL,
    task_id CHAR(36) NOT NULL,
    parent_comment_id CHAR(36),
    text TEXT NOT NULL,
    image VARCHAR(255),
    image_filename VARCHAR(255),
    attachment VARCHAR(255),
    attachment_filename VARCHAR(255),
    indent INT NOT NULL,
    created_by VARCHAR(80) NOT NULL,
    created_on TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (comment_id),
    CONSTRAINT fk_busybee_comment_task FOREIGN KEY (task_id) REFERENCES busybee_task(task_id)
);
