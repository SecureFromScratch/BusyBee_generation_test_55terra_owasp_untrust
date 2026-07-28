package com.securefromscratch.busybee.aicredential;

import java.util.Optional;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class AiCredentialRepository {
    private static final org.jooq.Table<?> CREDENTIALS = table(name("busybee_ai_credential"));
    private static final org.jooq.Field<String> USERNAME = field(name("username"), String.class);
    private static final org.jooq.Field<String> PROVIDER_TYPE = field(name("provider_type"), String.class);
    private static final org.jooq.Field<String> SECRET_REFERENCE = field(name("secret_reference"), String.class);
    private static final org.jooq.Field<String> CREDENTIAL_SUFFIX = field(name("credential_suffix"), String.class);

    private final DSLContext dsl;

    public AiCredentialRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public Optional<PersonalCredential> findForUsername(String username) {
        return dsl.select(PROVIDER_TYPE, SECRET_REFERENCE, CREDENTIAL_SUFFIX)
                .from(CREDENTIALS)
                .where(USERNAME.eq(username))
                .fetchOptional(record -> new PersonalCredential(
                        AiProvider.valueOf(record.get(PROVIDER_TYPE)),
                        record.get(SECRET_REFERENCE),
                        record.get(CREDENTIAL_SUFFIX)
                ));
    }

    public void save(String username, PersonalCredential credential) {
        dsl.insertInto(CREDENTIALS)
                .columns(USERNAME, PROVIDER_TYPE, SECRET_REFERENCE, CREDENTIAL_SUFFIX)
                .values(
                        username,
                        credential.provider().name(),
                        credential.secretReference(),
                        credential.suffix()
                )
                .onDuplicateKeyUpdate()
                .set(PROVIDER_TYPE, credential.provider().name())
                .set(SECRET_REFERENCE, credential.secretReference())
                .set(CREDENTIAL_SUFFIX, credential.suffix())
                .execute();
    }

    public void delete(String username) {
        dsl.deleteFrom(CREDENTIALS)
                .where(USERNAME.eq(username))
                .execute();
    }

    public record PersonalCredential(AiProvider provider, String secretReference, String suffix) {
    }
}
