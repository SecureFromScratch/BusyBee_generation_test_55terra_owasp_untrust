package com.securefromscratch.busybee.linkpreview;

import org.springframework.stereotype.Service;

@Service
public class TaskLinkPreviewService {
    private final TaskLinkPreviewRepository taskLinkPreviewRepository;

    public TaskLinkPreviewService(TaskLinkPreviewRepository taskLinkPreviewRepository) {
        this.taskLinkPreviewRepository = taskLinkPreviewRepository;
    }

    public SuccessResponse delete(TaskLinkPreviewRequest request) {
        taskLinkPreviewRepository.delete(request.taskid().exposeUnchecked(), request.url().exposeUnchecked());
        return new SuccessResponse(true);
    }
}
