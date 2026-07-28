package com.securefromscratch.busybee.ocr;

public class OcrExecutionException extends RuntimeException {
    public OcrExecutionException() {
        super("OCR conversion could not be completed.");
    }
}
