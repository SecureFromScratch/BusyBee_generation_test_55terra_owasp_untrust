package com.securefromscratch.busybee.task;

import java.security.Principal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@PreAuthorize("denyAll()")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('USER')")
    public TaskCreateResponse create(@RequestBody TaskCreateRequest request, Principal principal) {
        return taskService.create(request, principal.getName());
    }

    @PostMapping("/done")
    @PreAuthorize("hasRole('USER')")
    public TaskDoneResponse markDone(@RequestBody MarkTaskDoneRequest request) {
        return taskService.markDone(request);
    }

    @GetMapping("/tasks")
    @PreAuthorize("hasRole('USER')")
    public List<TaskResponse> list() {
        return taskService.list();
    }
}
