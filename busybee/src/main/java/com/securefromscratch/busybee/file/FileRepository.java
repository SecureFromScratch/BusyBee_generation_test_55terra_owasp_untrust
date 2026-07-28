package com.securefromscratch.busybee.file;

import java.util.Optional;
import java.util.UUID;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class FileRepository {
    private static final org.jooq.Table<?> FILES = table(name("busybee_file"));
    private static final org.jooq.Field<String> FILE_ID = field(name("file_id"), String.class);
    private static final org.jooq.Field<String> CONTENT_TYPE = field(name("content_type"), String.class);
    private static final org.jooq.Field<byte[]> CONTENTS = field(name("contents"), byte[].class);
    private static final org.jooq.Field<Boolean> IMAGE = field(name("image"), Boolean.class);

    private final DSLContext dsl;

    public FileRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public void store(StoredUpload upload, byte[] contents) {
        dsl.insertInto(FILES)
                .columns(FILE_ID, CONTENT_TYPE, CONTENTS, IMAGE)
                .values(upload.fileId().toString(), upload.contentType(), contents, upload.image())
                .execute();
    }

    public Optional<StoredFile> findById(UUID fileId) {
        return dsl.select(CONTENT_TYPE, CONTENTS, IMAGE)
                .from(FILES)
                .where(FILE_ID.eq(fileId.toString()))
                .fetchOptional(record -> new StoredFile(
                        record.get(CONTENT_TYPE),
                        record.get(CONTENTS),
                        record.get(IMAGE)
                ));
    }
}
