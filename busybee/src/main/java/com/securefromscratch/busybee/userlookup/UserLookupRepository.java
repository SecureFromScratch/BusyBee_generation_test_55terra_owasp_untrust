package com.securefromscratch.busybee.userlookup;

import java.util.List;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class UserLookupRepository {
    private static final org.jooq.Table<?> USERS = table(name("busybee_user"));
    private static final org.jooq.Field<String> USERNAME = field(name("username"), String.class);

    private final DSLContext dsl;

    public UserLookupRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public List<String> findUsernamesContaining(String query) {
        return dsl.select(USERNAME)
                .from(USERS)
                .where(USERNAME.containsIgnoreCase(query))
                .orderBy(USERNAME)
                .fetch(USERNAME);
    }
}
