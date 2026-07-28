package com.securefromscratch.busybee.entitlement;

import java.util.List;

import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.name;
import static org.jooq.impl.DSL.table;

@Repository
public class EntitlementRepository {
    private static final org.jooq.Table<?> ENTITLEMENTS = table(name("busybee_user_entitlement"));
    private static final org.jooq.Field<String> USERNAME = field(name("username"), String.class);
    private static final org.jooq.Field<String> ENTITLEMENT = field(name("entitlement"), String.class);

    private final DSLContext dsl;

    public EntitlementRepository(DSLContext dsl) {
        this.dsl = dsl;
    }

    public List<Entitlement> findForUsername(String username) {
        return dsl.select(ENTITLEMENT)
                .from(ENTITLEMENTS)
                .where(USERNAME.eq(username))
                .orderBy(ENTITLEMENT)
                .fetch(ENTITLEMENT)
                .stream()
                .map(Entitlement::valueOf)
                .toList();
    }

    public void replaceForUsername(String username, List<Entitlement> entitlements) {
        dsl.deleteFrom(ENTITLEMENTS)
                .where(USERNAME.eq(username))
                .execute();
        for (Entitlement entitlement : entitlements) {
            dsl.insertInto(ENTITLEMENTS)
                    .columns(USERNAME, ENTITLEMENT)
                    .values(username, entitlement.name())
                    .execute();
        }
    }
}
