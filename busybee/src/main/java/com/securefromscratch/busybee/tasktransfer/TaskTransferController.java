package com.securefromscratch.busybee.tasktransfer;

import java.io.IOException;
import java.security.Principal;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@PreAuthorize("denyAll()")
public class TaskTransferController {
    private final TaskTransferService taskTransferService;

    public TaskTransferController(TaskTransferService taskTransferService) {
        this.taskTransferService = taskTransferService;
    }

    @GetMapping("/extra/export")
    @PreAuthorize("hasRole('USER') and hasAuthority('EXPORT_ENABLED')")
    public ResponseEntity<byte[]> exportTasks() throws IOException {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("tasks.ser").build().toString())
                .body(taskTransferService.exportTasks());
    }

    @PostMapping(path = "/extra/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER') and hasAuthority('IMPORT_ENABLED')")
    public void importTasks(@RequestPart("file") MultipartFile file, Principal principal) throws IOException {
        taskTransferService.importTasks(file, principal.getName());
    }
}
