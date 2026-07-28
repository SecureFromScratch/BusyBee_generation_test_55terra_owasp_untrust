package com.securefromscratch.busybee.aicredential;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.prebuilt.ApiKey;
import org.owasp.untrust.vv.prebuilt.PendingApiKey;
import org.owasp.untrust.vv.visibility.secret.PendingSecret;

public final class PendingAiApiKey extends ValidatedWrappedValue<String> implements PendingSecret<String, ApiKey> {
    private static final int SUFFIX_LENGTH = 4;

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public PendingAiApiKey(String raw) {
        super(raw, new PendingApiKey.Traits());
    }

    public String suffix() {
        String apiKey = exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
        return apiKey.substring(apiKey.length() - SUFFIX_LENGTH);
    }
}
