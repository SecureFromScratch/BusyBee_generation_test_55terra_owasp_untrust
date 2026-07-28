package com.securefromscratch.busybee.ocr;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum OcrTextLayout {
    THREE(3),
    FOUR(4),
    SIX(6),
    SEVEN(7),
    EIGHT(8),
    ELEVEN(11),
    TWELVE(12),
    THIRTEEN(13);

    private final int value;

    OcrTextLayout(int value) {
        this.value = value;
    }

    @JsonCreator
    public static OcrTextLayout from(int value) {
        for (OcrTextLayout layout : values()) {
            if (layout.value == value) {
                return layout;
            }
        }
        throw new IllegalArgumentException("Unsupported OCR text layout.");
    }

    public int value() {
        return value;
    }
}
