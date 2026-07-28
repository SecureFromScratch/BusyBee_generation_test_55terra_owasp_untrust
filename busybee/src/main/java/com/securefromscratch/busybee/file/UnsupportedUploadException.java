package com.securefromscratch.busybee.file;

public class UnsupportedUploadException extends RuntimeException {
    public UnsupportedUploadException() {
        super("The uploaded file type is not supported.");
    }
}
