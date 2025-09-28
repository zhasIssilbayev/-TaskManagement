package kz.zhasissilbayev.taskservice.controller;

import jakarta.validation.Valid;
import kz.zhasissilbayev.taskservice.service.TaskService;
import kz.zhasissilbayev.taskservice.task.Task;
import kz.zhasissilbayev.taskservice.task.TaskFilter;
import kz.zhasissilbayev.taskservice.task.TaskPriority;
import kz.zhasissilbayev.taskservice.task.TaskStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaskController {
    private static final Logger log = LoggerFactory.getLogger(TaskController.class);

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getTasks(
            @RequestParam(name = "creatorId", required = false) Long creatorId,
            @RequestParam(name = "assignedUserId", required = false) Long assignedUserId,
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) TaskPriority priority,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber
    ) {
        TaskFilter filter = new TaskFilter(creatorId, assignedUserId, status, priority, pageSize, pageNumber);
        log.info("Called getTasks with filter {}", filter);
        var tasks = taskService.getAllByFilter(filter);
        log.info("Tasks returned");

        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable Long id
    ) {
        log.info("Called getTaskById id={}", id);
        var task = taskService.getTask(id);
        log.info("Returned task={}", task);

        return ResponseEntity.ok(task);
    }

    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(
            @RequestBody @Valid Task task
    ) {
        log.info("Called createTask with task={}", task);
        var createdTask = taskService.createTask(task);
        log.info("Created task={}", createdTask);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdTask);
    }

    @PutMapping("/tasks/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @RequestBody @Valid Task task
    ) {
        log.info("Called updateTask with task={}", task);
        var updatedTask = taskService.updateTask(id, task);
        log.info("Updated task={}", updatedTask);

        return ResponseEntity.ok(updatedTask);
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Task> deleteTask(
            @PathVariable Long id
    ) {
        log.info("Called deleteTask with id={}", id);
        var deletedTask = taskService.deleteTask(id);
        log.info("Deleted task={}", deletedTask);

        return ResponseEntity.ok(deletedTask);
    }

    @PostMapping("/tasks/{id}/start")
    public ResponseEntity<Task> startTask(
            @PathVariable Long id
    ) {

        log.info("Called startTask with id={}", id);
        var startedTask = taskService.startTask(id);
        log.info("Started task={}", startedTask);

        return ResponseEntity.ok(startedTask);
    }

    @PostMapping("/tasks/{id}/complete")
    public ResponseEntity<Task> completeTask(
            @PathVariable Long id
    ) {
        log.info("Called completeTask with id={}", id);
        var completedTask = taskService.completeTask(id);
        log.info("Completed task={}", completedTask);

        return ResponseEntity.ok(completedTask);
    }
}
