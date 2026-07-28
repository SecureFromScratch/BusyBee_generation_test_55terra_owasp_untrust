package com.securefromscratch.busybee.settings;

import java.util.Optional;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class UserSettingsRepository {
    private static final org.jooq.Table<?> SETTINGS = table(name("busybee_user_settings"));
    private static final org.jooq.Field<String> USERNAME = field(name("username"), String.class);
    private static final org.jooq.Field<Integer> SUMMARY_THRESHOLD_COMMENTS = field(
            name("summary_threshold_comments"),
            Integer.class
    );

    private final DSLContext dsl;

    public UserSettingsRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<Integer> findSummaryThreshold(String username) {
        return dsl.select(SUMMARY_THRESHOLD_COMMENTS)
                .from(SETTINGS)
                .where(USERNAME.eq(username))
                .fetchOptional(SUMMARY_THRESHOLD_COMMENTS);
    }

    public void saveSummaryThreshold(String username, int threshold) {
        dsl.insertInto(SETTINGS)
                .columns(USERNAME, SUMMARY_THRESHOLD_COMMENTS)
                .values(username, threshold)
                .onDuplicateKeyUpdate()
                .set(SUMMARY_THRESHOLD_COMMENTS, threshold)
                .execute();
    }
}
