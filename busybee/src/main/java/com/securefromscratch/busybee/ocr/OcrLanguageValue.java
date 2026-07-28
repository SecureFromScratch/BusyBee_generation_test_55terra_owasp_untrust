package com.securefromscratch.busybee.ocr;

import com.fasterxml.jackson.annotation.JsonCreator;
import org.owasp.untrust.valuedescriptors.Hardcoded;
import org.owasp.untrust.valuedescriptors.foundation.PubliclyExposed;
import org.owasp.untrust.vv.foundation.ValidatedWrappedValue;
import org.owasp.untrust.vv.traits.RareTraitsCaseWhereParsingIsTheWholeValidation;

import static org.owasp.untrust.valuedescriptors.Hardcoded.hardcoded;

public final class OcrLanguageValue extends ValidatedWrappedValue<OcrLanguage> implements PubliclyExposed<OcrLanguage> {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public OcrLanguageValue(String raw) {
        super(raw, new Traits());
    }

    @Override
    public OcrLanguage exposeUnchecked() {
        return exposeUnchecked(EXPOSE_HALF_BAKED_VALUE_INTENDED_FOR_INTERNAL_LIBRARY_USE_ONLY_MARKER);
    }

    public static final class Traits extends RareTraitsCaseWhereParsingIsTheWholeValidation<OcrLanguage> {
        @Override
        public Hardcoded descriptionInErrors() {
            return hardcoded("OCR language");
        }

        @Override
        public OcrLanguage parse(String raw) {
            return OcrLanguage.from(raw);
        }

        @Override
        public Bounds rawBounds() {
            return new Bounds(3, 7);
        }

        @Override
        public OcrLanguage normalize(OcrLanguage parsed) {
            return parsed;
        }
    }
}
