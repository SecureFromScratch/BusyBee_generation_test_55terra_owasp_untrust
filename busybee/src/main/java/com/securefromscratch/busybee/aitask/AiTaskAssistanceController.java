package com.securefromscratch.busybee.aitask;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class AiTaskAssistanceController {
    private final AiTaskAssistanceService aiTaskAssistanceService;

    public AiTaskAssistanceController(AiTaskAssistanceService aiTaskAssistanceService) {
        this.aiTaskAssistanceService = aiTaskAssistanceService;
    }

    @PostMapping("/ai/task/improve")
    @PreAuthorize("hasRole('USER')")
    public ImprovedTaskResponse improve(@RequestBody TaskAssistanceRequest request) {
        return aiTaskAssistanceService.improve(request);
    }

    @PostMapping("/ai/task/subtasks")
    @PreAuthorize("hasRole('USER')")
    public SubtasksResponse subtasks(@RequestBody TaskAssistanceRequest request) {
        return aiTaskAssistanceService.subtasks(request);
    }

    @PostMapping("/ai/task/ocr-structure")
    @PreAuthorize("hasRole('USER')")
    public OcrStructureResponse structureOcr(@RequestBody OcrStructureRequest request) {
        return aiTaskAssistanceService.structureOcr(request);
    }
}
