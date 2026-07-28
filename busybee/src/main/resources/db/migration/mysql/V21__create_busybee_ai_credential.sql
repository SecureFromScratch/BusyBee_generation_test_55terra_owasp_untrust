CREATE TABLE busybee_ai_credential (
    username VARCHAR(80) NOT NULL,
    provider_type VARCHAR(40) NOT NULL,
    secret_reference VARCHAR(80) NOT NULL,
    credential_suffix VARCHAR(4) NOT NULL,
    PRIMARY KEY (username),
    CONSTRAINT fk_busybee_ai_credential_user
        FOREIGN KEY (username) REFERENCES busybee_user(username)
);
