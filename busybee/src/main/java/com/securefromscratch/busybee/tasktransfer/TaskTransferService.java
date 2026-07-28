package com.securefromscratch.busybee.tasktransfer;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.securefromscratch.busybee.task.TaskRepository;
import com.securefromscratch.busybee.task.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TaskTransferService {
    private final TaskRepository taskRepository;
    private final TaskService taskService;
    private final ObjectMapper objectMapper;

    public TaskTransferService(TaskRepository taskRepository, TaskService taskService, ObjectMapper objectMapper) {
        this.taskRepository = taskRepository;
        this.taskService = taskService;
        this.objectMapper = objectMapper;
    }

    public byte[] exportTasks() throws IOException {
        List<ExportedTask> tasks = taskRepository.findAll().stream().map(task -> new ExportedTask(
                task.name(),
                task.description(),
                task.dueDate(),
                task.dueTime(),
                task.responsibilityOf()
        )).toList();
        return objectMapper.writeValueAsBytes(tasks);
    }

    public void importTasks(MultipartFile file, String createdBy) throws IOException {
        List<ImportedTask> tasks = objectMapper.readValue(file.getBytes(), new TypeReference<>() {
        });
        taskService.importTasks(tasks, createdBy);
    }
}
