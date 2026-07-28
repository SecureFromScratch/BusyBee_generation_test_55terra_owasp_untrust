package com.securefromscratch.busybee.entitlement;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.traits.EnumValidationTraits;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

public final class EntitlementValue extends ValidatedWrappedValue<Entitlement> implements PubliclyExposed<Entitlement> {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public EntitlementValue(String raw) {
        super(raw, new EnumValidationTraits<>(Entitlement.class, hardcoded("entitlement")));
    }

    @Override
    public Entitlement exposeUnchecked() {
        return exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
    }
}
