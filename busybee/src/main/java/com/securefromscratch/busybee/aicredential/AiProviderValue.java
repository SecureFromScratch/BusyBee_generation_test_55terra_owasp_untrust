package com.securefromscratch.busybee.aicredential;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.traits.EnumValidationTraits;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

public final class AiProviderValue extends ValidatedWrappedValue<AiProvider> implements PubliclyExposed<AiProvider> {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public AiProviderValue(String raw) {
        super(raw, new EnumValidationTraits<>(AiProvider.class, hardcoded("AI provider")));
    }

    @Override
    public AiProvider exposeUnchecked() {
        return exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
    }
}
