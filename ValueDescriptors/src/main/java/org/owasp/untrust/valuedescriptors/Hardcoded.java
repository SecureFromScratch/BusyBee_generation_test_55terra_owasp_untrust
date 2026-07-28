package org.owasp.untrust.valuedescriptors;

import org.owasp.untrust.buildmetadata.StringConcatenationSafe;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.valuedescriptors.foundation.StringDescriptor;
import org.owasp.untrust.valuedescriptors.foundation.ExposableWrappedValue;

@StringConcatenationSafe("Hardcoded values are defined in code and cannot contain user-controlled input, so concatenating them without delimiters in error messages won't cause issues.")
public class Hardcoded extends ExposableWrappedValue<String> implements StringDescriptor, PubliclyExposed<String> {
    public static Hardcoded hardcoded(String hardcodedString) {
        return new Hardcoded(hardcodedString);
    }

    public static Hardcoded of(String hardcodedString) {
        return new Hardcoded(hardcodedString);
    }

    private Hardcoded(String hardcodedString) {
        super(hardcodedString);
    }

    public Hardcoded concat(Hardcoded suffix) {
        return new Hardcoded(exposeUnchecked() + suffix.exposeUnchecked());
    }
}
