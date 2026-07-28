package org.owasp.untrust.valuedescriptors.foundation;

public interface ExposableValue<T> {
    T exposeUnchecked();
}
