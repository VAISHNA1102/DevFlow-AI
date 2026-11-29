package com.devflow.task.controller;

import com.devflow.task.dto.CreateTaskRequest;
import com.devflow.task.dto.TaskResponse;
import com.devflow.task.service.TaskService;
import com.devflow.task.dto.UpdateTaskRequest;
import com.devflow.task.entity.TaskStatus;
import com.devflow.task.entity.TaskPriority;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;


import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(
            @Valid @RequestBody CreateTaskRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID createdBy = UUID.fromString(jwt.getSubject());

        return taskService.createTask(request, createdBy);
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTaskById(
            @PathVariable UUID taskId) {

        return taskService.getTaskById(taskId);
    }

    @GetMapping("/project/{projectId}")
    public Page<TaskResponse> getTasksByProject(
            @PathVariable UUID projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return taskService.getTasksByProject(
                projectId,
                status,
                priority,
                search,
                pageable
        );
    }

    @GetMapping("/my")
    public Page<TaskResponse> getMyTasks(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {

        UUID userId = UUID.fromString(jwt.getSubject());

        return taskService.getMyTasks(userId, pageable);
    }

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
            @PathVariable UUID taskId,
            @Valid @RequestBody UpdateTaskRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID updatedBy = UUID.fromString(jwt.getSubject());

        return taskService.updateTask(
                taskId,
                request,
                updatedBy
        );
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID deletedBy = UUID.fromString(jwt.getSubject());

        taskService.deleteTask(taskId, deletedBy);
    }
}
