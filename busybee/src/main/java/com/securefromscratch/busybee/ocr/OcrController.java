package com.securefromscratch.busybee.ocr;

import java.io.IOException;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@PreAuthorize("denyAll()")
public class OcrController {
    private final OcrService ocrService;

    public OcrController(OcrService ocrService) {
        this.ocrService = ocrService;
    }

    @PostMapping("/ocr/image")
    @PreAuthorize("hasAuthority('OCR_ENABLED')")
    public OcrDraftResponse image(@RequestBody OcrImageRequest request) throws IOException, InterruptedException {
        return ocrService.extractFromStoredImage(request);
    }

    @PostMapping(path = "/ocr/extract", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('OCR_ENABLED')")
    public OcrDraftResponse extract(
            @RequestPart("ocrFields") OcrExtractFieldsRequest request,
            @RequestPart("file") MultipartFile file
    ) throws IOException, InterruptedException {
        return ocrService.extractFromUpload(request, file);
    }
}
