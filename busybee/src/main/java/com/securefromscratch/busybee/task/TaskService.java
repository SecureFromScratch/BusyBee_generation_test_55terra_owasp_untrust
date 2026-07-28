package com.securefromscratch.busybee.task;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import com.securefromscratch.busybee.comment.CommentService;
import com.securefromscratch.busybee.commentsummary.CommentSummaryService;
import com.securefromscratch.busybee.tasktransfer.ImportedTask;
import org.springframework.stereotype.Service;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final CommentService commentService;
    private final CommentSummaryService commentSummaryService;
    private final Clock clock;

    public TaskService(
            TaskRepository taskRepository,
            CommentService commentService,
            CommentSummaryService commentSummaryService,
            Clock clock
    ) {
        this.taskRepository = taskRepository;
        this.commentService = commentService;
        this.commentSummaryService = commentSummaryService;
        this.clock = clock;
    }

    public TaskCreateResponse create(TaskCreateRequest request, String createdBy) {
        UUID taskId = UUID.randomUUID();
        taskRepository.create(new TaskRepository.TaskRow(
                taskId,
                request.name().exposeUnchecked(),
                request.desc().map(value -> value.exposeUnchecked()).orElse(""),
                request.dueDate().map(value -> value.exposeUnchecked()).orElse(""),
                request.dueTime().map(value -> value.exposeUnchecked()).orElse(""),
                createdBy,
                clock.instant(),
                false,
                request.responsibilityOf().orElse(List.of()).stream().map(value -> value.exposeUnchecked()).toList()
        ));
        return new TaskCreateResponse(taskId.toString());
    }

    public TaskDoneResponse markDone(MarkTaskDoneRequest request) {
        taskRepository.markDone(request.taskid().exposeUnchecked());
        return new TaskDoneResponse(true);
    }

    public void importTasks(List<ImportedTask> tasks, String createdBy) {
        tasks.forEach(task -> taskRepository.create(new TaskRepository.TaskRow(
                UUID.randomUUID(),
                task.name().exposeUnchecked(),
                task.desc().map(value -> value.exposeUnchecked()).orElse(""),
                task.dueDate().map(value -> value.exposeUnchecked()).orElse(""),
                task.dueTime().map(value -> value.exposeUnchecked()).orElse(""),
                createdBy,
                clock.instant(),
                false,
                task.responsibilityOf().orElse(List.of()).stream().map(value -> value.exposeUnchecked()).toList()
        )));
    }

    public List<TaskResponse> list() {
        return taskRepository.findAll().stream().map(task -> new TaskResponse(
                task.taskId().toString(),
                task.name(),
                task.description(),
                task.dueDate(),
                task.dueTime(),
                task.createdBy(),
                task.responsibilityOf(),
                task.creationDatetime().toString(),
                task.done(),
                commentSummaryService.summaryForTask(task.taskId()),
                List.of(),
                commentService.findByTaskId(task.taskId())
        )).toList();
    }
}
