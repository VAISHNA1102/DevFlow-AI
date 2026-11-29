package com.devflow.task.controller;

import com.devflow.task.dto.TaskActivityResponse;
import com.devflow.task.service.TaskActivityService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks/{taskId}/activities")
public class TaskActivityController {

    private final TaskActivityService activityService;

    public TaskActivityController(TaskActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public Page<TaskActivityResponse> getActivities(
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        // The JWT is supplied by Spring Security.
        UUID userId = UUID.fromString(jwt.getSubject());

        return activityService.getActivities(taskId, pageable);
    }
}