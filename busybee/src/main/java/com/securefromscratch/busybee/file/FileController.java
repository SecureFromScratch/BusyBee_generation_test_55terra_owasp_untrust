package com.securefromscratch.busybee.file;

import org.owasp.untrust.vv.ViewableUuidValue;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class FileController {
    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/image")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> image(@RequestParam("img") ViewableUuidValue imageId) {
        StoredFile image = fileStorageService.requireImage(imageId.exposeUnchecked());
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.contents());
    }

    @GetMapping("/attachment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<byte[]> attachment(@RequestParam("file") ViewableUuidValue attachmentId) {
        StoredFile attachment = fileStorageService.requireAttachment(attachmentId.exposeUnchecked());
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(attachment.contentType())).body(attachment.contents());
    }
}
