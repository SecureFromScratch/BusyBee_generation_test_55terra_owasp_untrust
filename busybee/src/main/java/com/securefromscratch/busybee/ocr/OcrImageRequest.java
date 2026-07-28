package com.securefromscratch.busybee.ocr;

import org.owasp.untrust.vv.ViewableUuidValue;

public record OcrImageRequest(ViewableUuidValue image, OcrLanguageValue language, OcrTextLayoutValue textLayout) {
}
