CREATE TABLE busybee_user_entitlement (
    username VARCHAR(80) NOT NULL,
    entitlement VARCHAR(40) NOT NULL,
    PRIMARY KEY (username, entitlement),
    CONSTRAINT fk_busybee_user_entitlement_user
        FOREIGN KEY (username) REFERENCES busybee_user(username)
);
