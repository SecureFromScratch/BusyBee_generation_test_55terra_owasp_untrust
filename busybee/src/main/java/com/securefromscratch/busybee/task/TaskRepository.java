package com.securefromscratch.busybee.task;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class TaskRepository {
    private static final org.jooq.Table<?> TASKS = table(name("busybee_task"));
    private static final org.jooq.Table<?> RESPONSIBILITIES = table(name("busybee_task_responsibility"));
    private static final org.jooq.Field<String> TASK_ID = field(name("task_id"), String.class);
    private static final org.jooq.Field<String> NAME = field(name("name"), String.class);
    private static final org.jooq.Field<String> DESCRIPTION = field(name("description"), String.class);
    private static final org.jooq.Field<String> DUE_DATE = field(name("due_date"), String.class);
    private static final org.jooq.Field<String> DUE_TIME = field(name("due_time"), String.class);
    private static final org.jooq.Field<String> CREATED_BY = field(name("created_by"), String.class);
    private static final org.jooq.Field<Instant> CREATION_DATETIME = field(name("creation_datetime"), Instant.class);
    private static final org.jooq.Field<Boolean> DONE = field(name("done"), Boolean.class);
    private static final org.jooq.Field<String> RESPONSIBILITY_TASK_ID = field(name("task_id"), String.class);
    private static final org.jooq.Field<String> RESPONSIBILITY_USERNAME = field(name("username"), String.class);

    private final DSLContext dsl;

    public TaskRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public void create(TaskRow task) {
        dsl.insertInto(TASKS)
                .columns(TASK_ID, NAME, DESCRIPTION, DUE_DATE, DUE_TIME, CREATED_BY, CREATION_DATETIME, DONE)
                .values(
                        task.taskId().toString(),
                        task.name(),
                        task.description(),
                        task.dueDate(),
                        task.dueTime(),
                        task.createdBy(),
                        task.creationDatetime(),
                        false
                )
                .execute();
        task.responsibilityOf().forEach(username -> dsl.insertInto(RESPONSIBILITIES)
                .columns(RESPONSIBILITY_TASK_ID, RESPONSIBILITY_USERNAME)
                .values(task.taskId().toString(), username)
                .execute());
    }

    public void markDone(UUID taskId) {
        dsl.update(TASKS).set(DONE, true).where(TASK_ID.eq(taskId.toString())).execute();
    }

    public List<TaskRow> findAll() {
        return dsl.select(TASK_ID, NAME, DESCRIPTION, DUE_DATE, DUE_TIME, CREATED_BY, CREATION_DATETIME, DONE)
                .from(TASKS)
                .orderBy(CREATION_DATETIME)
                .fetch(record -> new TaskRow(
                        UUID.fromString(record.get(TASK_ID)),
                        record.get(NAME),
                        record.get(DESCRIPTION),
                        record.get(DUE_DATE),
                        record.get(DUE_TIME),
                        record.get(CREATED_BY),
                        record.get(CREATION_DATETIME),
                        record.get(DONE),
                        findResponsibilities(UUID.fromString(record.get(TASK_ID)))
                ));
    }

    private List<String> findResponsibilities(UUID taskId) {
        return dsl.select(RESPONSIBILITY_USERNAME)
                .from(RESPONSIBILITIES)
                .where(RESPONSIBILITY_TASK_ID.eq(taskId.toString()))
                .orderBy(RESPONSIBILITY_USERNAME)
                .fetch(RESPONSIBILITY_USERNAME);
    }

    public record TaskRow(
            UUID taskId,
            String name,
            String description,
            String dueDate,
            String dueTime,
            String createdBy,
            Instant creationDatetime,
            boolean done,
            List<String> responsibilityOf
    ) {
    }
}
