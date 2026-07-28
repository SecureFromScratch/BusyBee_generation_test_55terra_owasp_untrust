package com.securefromscratch.busybee.aitask;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AiTaskAssistanceService {
    public ImprovedTaskResponse improve(TaskAssistanceRequest request) {
        return new ImprovedTaskResponse("Improved task title", "Improved task description.");
    }

    public SubtasksResponse subtasks(TaskAssistanceRequest request) {
        return new SubtasksResponse(List.of("First subtask", "Second subtask"));
    }

    public OcrStructureResponse structureOcr(OcrStructureRequest request) {
        return new OcrStructureResponse("OCR task title", "Structured from OCR text.", List.of());
    }
}
