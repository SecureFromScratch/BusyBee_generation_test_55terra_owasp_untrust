package com.securefromscratch.busybee.file;

public class FileNotFoundException extends RuntimeException {
    public FileNotFoundException() {
        super("File was not found.");
    }
}
