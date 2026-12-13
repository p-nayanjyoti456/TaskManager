
package com.example.taskmanager2.controller;

import com.example.taskmanager2.dto.TaskRequest;
import com.example.taskmanager2.dto.TaskResponse;
import com.example.taskmanager2.entity.Task;
import com.example.taskmanager2.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    private TaskResponse toTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted()
        );
    }

    // Create a task
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request) {

        Task task = new Task(
                request.getTitle(),
                request.getDescription()
        );

        Task createdTask = taskService.createTask(task);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toTaskResponse(createdTask));
    }

    // Get all tasks
    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks()
                .stream()
                .map(this::toTaskResponse)
                .toList();
    }



    // Get task by ID
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return toTaskResponse(task);
    }

    // Delete task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        Task updatedTask = new Task(
                request.getTitle(),
                request.getDescription()
        );

        updatedTask.setCompleted(request.isCompleted());

        Task savedTask = taskService.updateTask(id, updatedTask);

        return toTaskResponse(savedTask);
    }

    @GetMapping("/page")
    public Page<TaskResponse> getTasksPaginated(
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return taskService.getAllTasks(pageable)
                .map(this::toTaskResponse);
    }




}
