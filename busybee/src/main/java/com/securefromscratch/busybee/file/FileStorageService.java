package com.securefromscratch.busybee.file;

import java.io.IOException;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    private final FileRepository fileRepository;

    public FileStorageService(FileRepository fileRepository) {
        this.fileRepository = fileRepository;
    }

    public StoredUpload store(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        FileType fileType = FileType.from(filename);
        StoredUpload upload = new StoredUpload(UUID.randomUUID(), filename, fileType.contentType(), fileType.image());
        fileRepository.store(upload, file.getBytes());
        return upload;
    }

    public byte[] imageContents(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        FileType fileType = FileType.from(filename);
        if (!fileType.image()) {
            throw new UnsupportedUploadException();
        }
        return file.getBytes();
    }

    public StoredFile requireImage(UUID fileId) {
        StoredFile file = requireFile(fileId);
        if (!file.image()) {
            throw new FileNotFoundException();
        }
        return file;
    }

    public StoredFile requireAttachment(UUID fileId) {
        StoredFile file = requireFile(fileId);
        if (file.image()) {
            throw new FileNotFoundException();
        }
        return file;
    }

    private StoredFile requireFile(UUID fileId) {
        return fileRepository.findById(fileId).orElseThrow(FileNotFoundException::new);
    }

    private enum FileType {
        PNG(".png", "image/png", true),
        JPG(".jpg", "image/jpeg", true),
        JPEG(".jpeg", "image/jpeg", true),
        GIF(".gif", "image/gif", true),
        WEBP(".webp", "image/webp", true),
        SVG(".svg", "image/svg+xml", true),
        TXT(".txt", "text/plain", false),
        PDF(".pdf", "application/pdf", false),
        DOC(".doc", "application/octet-stream", false),
        DOCX(".docx", "application/octet-stream", false);

        private final String suffix;
        private final String contentType;
        private final boolean image;

        FileType(String suffix, String contentType, boolean image) {
            this.suffix = suffix;
            this.contentType = contentType;
            this.image = image;
        }

        static FileType from(String filename) {
            if (filename.isBlank() || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                throw new UnsupportedUploadException();
            }
            String lowerCaseFilename = filename.toLowerCase(java.util.Locale.ROOT);
            for (FileType fileType : values()) {
                if (lowerCaseFilename.endsWith(fileType.suffix)) {
                    return fileType;
                }
            }
            throw new UnsupportedUploadException();
        }

        String contentType() {
            return contentType;
        }

        boolean image() {
            return image;
        }
    }
}
