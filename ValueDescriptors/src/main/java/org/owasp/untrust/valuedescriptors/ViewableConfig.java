package org.owasp.untrust.valuedescriptors;

import org.owasp.untrust.valuedescriptors.foundation.ConfigBase;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;

public class ViewableConfig<T> extends ConfigBase<T> implements PubliclyExposed<T> {
    public ViewableConfig(T configValue) {
        super(configValue);
    }
}
