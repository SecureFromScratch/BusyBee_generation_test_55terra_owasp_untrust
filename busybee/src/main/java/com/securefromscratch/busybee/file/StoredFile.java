package com.securefromscratch.busybee.file;

public record StoredFile(String contentType, byte[] contents, boolean image) {
}
