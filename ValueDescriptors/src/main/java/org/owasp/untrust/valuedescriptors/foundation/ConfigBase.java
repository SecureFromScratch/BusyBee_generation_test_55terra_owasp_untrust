package org.owasp.untrust.valuedescriptors.foundation;

public abstract class ConfigBase<T> extends ExposableWrappedValue<T>{
    public ConfigBase(T configValue) {
        super(configValue);
    }
}
