package com.securefromscratch.busybee.comment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.max;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class CommentRepository {
    private static final org.jooq.Table<?> COMMENTS = table(name("busybee_comment"));
    private static final org.jooq.Field<String> COMMENT_ID = field(name("comment_id"), String.class);
    private static final org.jooq.Field<String> TASK_ID = field(name("task_id"), String.class);
    private static final org.jooq.Field<String> PARENT_COMMENT_ID = field(name("parent_comment_id"), String.class);
    private static final org.jooq.Field<String> TEXT = field(name("text"), String.class);
    private static final org.jooq.Field<String> IMAGE = field(name("image"), String.class);
    private static final org.jooq.Field<String> IMAGE_FILENAME = field(name("image_filename"), String.class);
    private static final org.jooq.Field<String> ATTACHMENT = field(name("attachment"), String.class);
    private static final org.jooq.Field<String> ATTACHMENT_FILENAME = field(name("attachment_filename"), String.class);
    private static final org.jooq.Field<Integer> INDENT = field(name("indent"), Integer.class);
    private static final org.jooq.Field<String> CREATED_BY = field(name("created_by"), String.class);
    private static final org.jooq.Field<Instant> CREATED_ON = field(name("created_on"), Instant.class);

    private final DSLContext dsl;

    public CommentRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public void create(NewComment comment) {
        if (comment.parentCommentId().isPresent()) {
            dsl.insertInto(COMMENTS)
                    .columns(COMMENT_ID, TASK_ID, PARENT_COMMENT_ID, TEXT, INDENT, CREATED_BY, CREATED_ON)
                    .values(
                            comment.commentId().toString(),
                            comment.taskId().toString(),
                            comment.parentCommentId().get().toString(),
                            comment.text(),
                            comment.indent(),
                            comment.createdBy(),
                            comment.createdOn()
                    )
                    .execute();
            return;
        }

        dsl.insertInto(COMMENTS)
                .columns(COMMENT_ID, TASK_ID, TEXT, INDENT, CREATED_BY, CREATED_ON)
                .values(
                        comment.commentId().toString(),
                        comment.taskId().toString(),
                        comment.text(),
                        comment.indent(),
                        comment.createdBy(),
                        comment.createdOn()
                )
                .execute();
    }

    public int indentForParent(UUID taskId, UUID parentCommentId) {
        return dsl.select(INDENT)
                .from(COMMENTS)
                .where(TASK_ID.eq(taskId.toString()))
                .and(COMMENT_ID.eq(parentCommentId.toString()))
                .fetchOptional(INDENT)
                .map(indent -> indent + 1)
                .orElse(0);
    }

    public void attachFile(UUID commentId, StoredCommentFile file) {
        if (file.image()) {
            dsl.update(COMMENTS)
                    .set(IMAGE, file.fileId().toString())
                    .set(IMAGE_FILENAME, file.originalFilename())
                    .where(COMMENT_ID.eq(commentId.toString()))
                    .execute();
            return;
        }

        dsl.update(COMMENTS)
                .set(ATTACHMENT, file.fileId().toString())
                .set(ATTACHMENT_FILENAME, file.originalFilename())
                .where(COMMENT_ID.eq(commentId.toString()))
                .execute();
    }

    public List<CommentRow> findByTaskId(UUID taskId) {
        return dsl.select(
                        COMMENT_ID,
                        TEXT,
                        IMAGE,
                        IMAGE_FILENAME,
                        ATTACHMENT,
                        ATTACHMENT_FILENAME,
                        INDENT,
                        CREATED_BY,
                        CREATED_ON
                )
                .from(COMMENTS)
                .where(TASK_ID.eq(taskId.toString()))
                .orderBy(CREATED_ON)
                .fetch(record -> new CommentRow(
                        UUID.fromString(record.get(COMMENT_ID)),
                        taskId,
                        Optional.empty(),
                        record.get(TEXT),
                        record.get(IMAGE),
                        record.get(IMAGE_FILENAME),
                        record.get(ATTACHMENT),
                        record.get(ATTACHMENT_FILENAME),
                        record.get(INDENT),
                        record.get(CREATED_BY),
                        record.get(CREATED_ON)
                ));
    }

    public ThreadState nonImageThreadState(UUID taskId) {
        int commentCount = dsl.selectCount()
                .from(COMMENTS)
                .where(TASK_ID.eq(taskId.toString()))
                .and(IMAGE.isNull())
                .fetchOne(0, int.class);
        Optional<Instant> latestCommentAt = dsl.select(max(CREATED_ON))
                .from(COMMENTS)
                .where(TASK_ID.eq(taskId.toString()))
                .and(IMAGE.isNull())
                .fetchOptional(max(CREATED_ON));
        return new ThreadState(commentCount, latestCommentAt);
    }

    public record CommentRow(
            UUID commentId,
            UUID taskId,
            Optional<UUID> parentCommentId,
            String text,
            String image,
            String imageFilename,
            String attachment,
            String attachmentFilename,
            int indent,
            String createdBy,
            Instant createdOn
    ) {
    }

    public record ThreadState(int commentCount, Optional<Instant> latestCommentAt) {
    }

    public record NewComment(
            UUID commentId,
            UUID taskId,
            Optional<UUID> parentCommentId,
            String text,
            int indent,
            String createdBy,
            Instant createdOn
    ) {
    }

    public record StoredCommentFile(UUID fileId, String originalFilename, boolean image) {
    }
}
