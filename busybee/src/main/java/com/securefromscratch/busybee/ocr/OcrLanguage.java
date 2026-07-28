package com.securefromscratch.busybee.ocr;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum OcrLanguage {
    eng,
    heb,
    eng_heb;

    @JsonCreator
    public static OcrLanguage from(String value) {
        return switch (value) {
            case "eng" -> eng;
            case "heb" -> heb;
            case "eng+heb" -> eng_heb;
            default -> throw new IllegalArgumentException("Unsupported OCR language.");
        };
    }

    public String tesseractValue() {
        return switch (this) {
            case eng -> "eng";
            case heb -> "heb";
            case eng_heb -> "eng+heb";
        };
    }
}
