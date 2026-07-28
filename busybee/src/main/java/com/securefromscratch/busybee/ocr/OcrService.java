package com.securefromscratch.busybee.ocr;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

import com.securefromscratch.busybee.file.FileStorageService;
import com.securefromscratch.busybee.file.StoredFile;
import org.owasp.untrust.boxedpath.BoxedPath;
import org.owasp.untrust.boxedpath.PathSandbox;
import org.owasp.untrust.saferprocess.ProcessBuilder;
import org.owasp.untrust.valuedescriptors.Hardcoded;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OcrService {
    private static final Hardcoded TESSERACT_EXECUTABLE = Hardcoded.of(
            "../tesseract_mock_java/build/install/tesseract_mock_java/bin/tesseract_mock_java"
    );
    private static final PathSandbox TEMPORARY_DIRECTORY = PathSandbox.boxroot("/tmp");

    private final FileStorageService fileStorageService;

    public OcrService(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    public OcrDraftResponse extractFromStoredImage(OcrImageRequest request) throws IOException, InterruptedException {
        StoredFile image = fileStorageService.requireImage(request.image().exposeUnchecked());
        String rawText = extract(
                image.contents(),
                request.language().exposeUnchecked(),
                request.textLayout().exposeUnchecked()
        );
        return draftFrom(rawText);
    }

    public OcrDraftResponse extractFromUpload(OcrExtractFieldsRequest request, MultipartFile file)
            throws IOException, InterruptedException {
        String rawText = extract(
                fileStorageService.imageContents(file),
                request.language().exposeUnchecked(),
                request.textLayout().exposeUnchecked()
        );
        return draftFrom(rawText);
    }

    private String extract(byte[] imageBytes, OcrLanguage language, OcrTextLayout textLayout)
            throws IOException, InterruptedException {
        BoxedPath temporaryImage = TEMPORARY_DIRECTORY.resolve(UUID.randomUUID().toString());
        try {
            Files.write(temporaryImage, imageBytes);
            Process process = ProcessBuilder.start(
                    TESSERACT_EXECUTABLE,
                    List.of(
                            temporaryImage.toString(),
                            "stdout",
                            "-l",
                            language.tesseractValue(),
                            "--psm",
                            Integer.toString(textLayout.value())
                    )
            );
            byte[] output = process.getInputStream().readAllBytes();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new OcrExecutionException();
            }
            return new String(output, StandardCharsets.UTF_8).strip();
        } finally {
            Files.deleteIfExists(temporaryImage);
        }
    }

    private OcrDraftResponse draftFrom(String rawText) {
        List<String> lines = rawText.lines().filter(line -> !line.isBlank()).toList();
        if (lines.size() < 2) {
            throw new OcrExecutionException();
        }
        String title = lines.getFirst();
        String description = rawText.substring(title.length()).strip();
        return new OcrDraftResponse(title, description, rawText);
    }
}
