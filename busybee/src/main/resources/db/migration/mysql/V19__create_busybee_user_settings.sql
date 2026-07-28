CREATE TABLE busybee_user_settings (
    username VARCHAR(80) NOT NULL,
    summary_threshold_comments INT NOT NULL,
    PRIMARY KEY (username),
    CONSTRAINT fk_busybee_user_settings_user
        FOREIGN KEY (username) REFERENCES busybee_user(username)
);
