package com.securefromscratch.busybee.ocr;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.valuedescriptors.Hardcoded;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.traits.RareTraitsCaseWhereParsingIsTheWholeValidation;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

public final class OcrTextLayoutValue extends ValidatedWrappedValue<OcrTextLayout> implements PubliclyExposed<OcrTextLayout> {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public OcrTextLayoutValue(int raw) {
        super(Integer.toString(raw), new Traits());
    }

    @Override
    public OcrTextLayout exposeUnchecked() {
        return exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
    }

    public static final class Traits extends RareTraitsCaseWhereParsingIsTheWholeValidation<OcrTextLayout> {
        @Override
        public Hardcoded descriptionInErrors() {
            return hardcoded("OCR text layout");
        }

        @Override
        public OcrTextLayout parse(String raw) {
            return OcrTextLayout.from(Integer.parseInt(raw));
        }

        @Override
        public Bounds rawBounds() {
            return new Bounds(1, 2);
        }

        @Override
        public OcrTextLayout normalize(OcrTextLayout parsed) {
            return parsed;
        }
    }
}
