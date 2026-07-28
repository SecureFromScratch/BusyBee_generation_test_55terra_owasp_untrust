package com.securefromscratch.busybee.file;

import java.util.UUID;

public record StoredUpload(UUID fileId, String originalFilename, String contentType, boolean image) {
}
