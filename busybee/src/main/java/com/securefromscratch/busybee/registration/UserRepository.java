package com.securefromscratch.busybee.registration;

import java.time.Instant;
import java.util.Optional;
import java.util.List;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.selectOne;
import static org.jooq.impl.DSL.table;

@Repository
public class UserRepository {
    private static final org.jooq.Table<?> USERS = table(name("busybee_user"));
    private static final org.jooq.Field<String> USERNAME = field(name("username"), String.class);
    private static final org.jooq.Field<String> PASSWORD_HASH = field(name("password_hash"), String.class);
    private static final org.jooq.Field<Instant> CREATED_AT = field(name("created_at"), Instant.class);

    private final DSLContext dsl;

    public UserRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public boolean existsByUsername(String username) {
        return dsl.fetchExists(selectOne().from(USERS).where(USERNAME.eq(username)));
    }

    public void create(String username, String passwordHash, Instant createdAt) {
        dsl.insertInto(USERS)
                .columns(USERNAME, PASSWORD_HASH, CREATED_AT)
                .values(username, passwordHash, createdAt)
                .execute();
    }

    public Optional<String> findPasswordHash(String username) {
        return dsl.select(PASSWORD_HASH)
                .from(USERS)
                .where(USERNAME.eq(username))
                .fetchOptional(PASSWORD_HASH);
    }

    public void replacePasswordHash(String username, String passwordHash) {
        dsl.update(USERS)
                .set(PASSWORD_HASH, passwordHash)
                .where(USERNAME.eq(username))
                .execute();
    }

    public List<String> findUsernamesContaining(String query) {
        return dsl.select(USERNAME)
                .from(USERS)
                .where(USERNAME.containsIgnoreCase(query))
                .orderBy(USERNAME)
                .fetch(USERNAME);
    }
}
