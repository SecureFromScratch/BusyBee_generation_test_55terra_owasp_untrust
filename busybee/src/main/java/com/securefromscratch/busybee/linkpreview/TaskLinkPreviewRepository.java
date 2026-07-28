package com.securefromscratch.busybee.linkpreview;

import java.util.UUID;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class TaskLinkPreviewRepository {
    private static final org.jooq.Table<?> PREVIEWS = table(name("busybee_task_link_preview"));
    private static final org.jooq.Field<String> TASK_ID = field(name("task_id"), String.class);
    private static final org.jooq.Field<String> URL = field(name("url"), String.class);

    private final DSLContext dsl;

    public TaskLinkPreviewRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public void delete(UUID taskId, String url) {
        dsl.deleteFrom(PREVIEWS)
                .where(TASK_ID.eq(taskId.toString()))
                .and(URL.eq(url))
                .execute();
    }
}
