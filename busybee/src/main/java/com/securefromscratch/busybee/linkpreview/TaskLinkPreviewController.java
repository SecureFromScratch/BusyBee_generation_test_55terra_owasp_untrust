package com.securefromscratch.busybee.linkpreview;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class TaskLinkPreviewController {
    private final TaskLinkPreviewService taskLinkPreviewService;

    public TaskLinkPreviewController(TaskLinkPreviewService taskLinkPreviewService) {
        this.taskLinkPreviewService = taskLinkPreviewService;
    }

    @PostMapping("/link-preview/task/delete")
    @PreAuthorize("hasRole('USER')")
    public SuccessResponse delete(@RequestBody TaskLinkPreviewRequest request) {
        return taskLinkPreviewService.delete(request);
    }
}
