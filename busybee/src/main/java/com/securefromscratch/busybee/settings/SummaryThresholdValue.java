package com.securefromscratch.busybee.settings;

import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.valuedescriptors.Hardcoded;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.traits.BoundedValueTraits;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

public final class SummaryThresholdValue extends ValidatedWrappedValue<Integer> implements PubliclyExposed<Integer> {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public SummaryThresholdValue(int raw) {
        super(Integer.toString(raw), new Traits());
    }

    @Override
    public Integer exposeUnchecked() {
        return exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
    }

    public static final class Traits extends BoundedValueTraits<Integer> {
        @Override
        public Hardcoded descriptionInErrors() {
            return hardcoded("summary threshold");
        }

        @Override
        public Integer parse(String raw) {
            return Integer.parseInt(raw);
        }

        @Override
        public Integer normalize(Integer parsed) {
            return parsed;
        }

        @Override
        public Bounds rawBounds() {
            return new Bounds(1, 2);
        }

        @Override
        public Optional<Bounds> valueBounds() {
            return Optional.of(new Bounds(5, 15));
        }

        @Override
        public int valueForBounds(Integer normalized) {
            return normalized;
        }
    }
}
