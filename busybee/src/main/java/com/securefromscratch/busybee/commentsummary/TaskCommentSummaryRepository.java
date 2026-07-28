package com.securefromscratch.busybee.commentsummary;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class TaskCommentSummaryRepository {
    private static final org.jooq.Table<?> SUMMARIES = table(name("busybee_task_comment_summary"));
    private static final org.jooq.Field<String> TASK_ID = field(name("task_id"), String.class);
    private static final org.jooq.Field<String> SUMMARY = field(name("summary"), String.class);
    private static final org.jooq.Field<Integer> SUMMARIZED_COMMENT_COUNT = field(
            name("summarized_comment_count"),
            Integer.class
    );
    private static final org.jooq.Field<Instant> SUMMARIZED_LATEST_COMMENT_AT = field(
            name("summarized_latest_comment_at"),
            Instant.class
    );
    private static final org.jooq.Field<String> GENERATED_BY = field(name("generated_by"), String.class);
    private static final org.jooq.Field<String> CREDENTIAL_SOURCE = field(name("credential_source"), String.class);
    private static final org.jooq.Field<Instant> GENERATED_AT = field(name("generated_at"), Instant.class);

    private final DSLContext dsl;

    public TaskCommentSummaryRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<StoredCommentSummary> findByTaskId(UUID taskId) {
        return dsl.select(
                        SUMMARY,
                        SUMMARIZED_COMMENT_COUNT,
                        SUMMARIZED_LATEST_COMMENT_AT,
                        GENERATED_BY,
                        CREDENTIAL_SOURCE,
                        GENERATED_AT
                )
                .from(SUMMARIES)
                .where(TASK_ID.eq(taskId.toString()))
                .fetchOptional(record -> new StoredCommentSummary(
                        record.get(SUMMARY),
                        record.get(SUMMARIZED_COMMENT_COUNT),
                        record.get(SUMMARIZED_LATEST_COMMENT_AT),
                        record.get(GENERATED_BY),
                        record.get(CREDENTIAL_SOURCE),
                        record.get(GENERATED_AT)
                ));
    }

    public void save(UUID taskId, StoredCommentSummary summary) {
        dsl.insertInto(SUMMARIES)
                .columns(
                        TASK_ID,
                        SUMMARY,
                        SUMMARIZED_COMMENT_COUNT,
                        SUMMARIZED_LATEST_COMMENT_AT,
                        GENERATED_BY,
                        CREDENTIAL_SOURCE,
                        GENERATED_AT
                )
                .values(
                        taskId.toString(),
                        summary.summary(),
                        summary.summarizedCommentCount(),
                        summary.summarizedLatestCommentAt(),
                        summary.generatedBy(),
                        summary.credentialSource(),
                        summary.generatedAt()
                )
                .onDuplicateKeyUpdate()
                .set(SUMMARY, summary.summary())
                .set(SUMMARIZED_COMMENT_COUNT, summary.summarizedCommentCount())
                .set(SUMMARIZED_LATEST_COMMENT_AT, summary.summarizedLatestCommentAt())
                .set(GENERATED_BY, summary.generatedBy())
                .set(CREDENTIAL_SOURCE, summary.credentialSource())
                .set(GENERATED_AT, summary.generatedAt())
                .execute();
    }

    public record StoredCommentSummary(
            String summary,
            int summarizedCommentCount,
            Instant summarizedLatestCommentAt,
            String generatedBy,
            String credentialSource,
            Instant generatedAt
    ) {
    }
}
