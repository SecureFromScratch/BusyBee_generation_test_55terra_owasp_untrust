package org.owasp.untrust.valuedescriptors.foundation;

public interface PubliclyExposed<T> extends ExposableValue<T>, PubliclyRepresentable {
    @Override
    default String toPublicString() {
        return exposeUnchecked().toString();
    }

    default T value() {
        return exposeUnchecked();
    }
}
