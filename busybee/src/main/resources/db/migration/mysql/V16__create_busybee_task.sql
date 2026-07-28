CREATE TABLE busybee_task (
    task_id CHAR(36) NOT NULL,
    name VARCHAR(10000) NOT NULL,
    description TEXT NOT NULL,
    due_date VARCHAR(10) NOT NULL,
    due_time VARCHAR(8) NOT NULL,
    created_by VARCHAR(80) NOT NULL,
    creation_datetime TIMESTAMP(6) NOT NULL,
    done BOOLEAN NOT NULL,
    PRIMARY KEY (task_id)
);

CREATE TABLE busybee_task_responsibility (
    task_id CHAR(36) NOT NULL,
    username VARCHAR(80) NOT NULL,
    PRIMARY KEY (task_id, username),
    CONSTRAINT fk_busybee_task_responsibility_task
        FOREIGN KEY (task_id) REFERENCES busybee_task(task_id)
);
