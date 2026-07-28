package org.owasp.untrust.valuedescriptors;

import org.owasp.untrust.valuedescriptors.foundation.ConfigBase;

public class RedactedConfig<T> extends ConfigBase<T> {
    public RedactedConfig(T configValue) {
        super(configValue);
    }

    @Override
    public String toPublicString() {
        return "[redacted]";
    }
}
