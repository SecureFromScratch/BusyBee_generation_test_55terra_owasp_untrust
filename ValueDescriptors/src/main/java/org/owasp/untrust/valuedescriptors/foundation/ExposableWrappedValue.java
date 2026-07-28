package org.owasp.untrust.valuedescriptors.foundation;

public abstract class ExposableWrappedValue<T> implements ExposableValue<T>, PubliclyRepresentable {
    private T m_hiddenValue;

    public ExposableWrappedValue(T value) {
        m_hiddenValue = value;
    }

    @Override
    public T exposeUnchecked() {
        return m_hiddenValue;
    }

    @Override
    public String toString() {
        return toPublicString();
    }
}
