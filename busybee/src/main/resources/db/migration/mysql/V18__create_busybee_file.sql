CREATE TABLE busybee_file (
    file_id CHAR(36) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    contents LONGBLOB NOT NULL,
    image BOOLEAN NOT NULL,
    PRIMARY KEY (file_id)
);
