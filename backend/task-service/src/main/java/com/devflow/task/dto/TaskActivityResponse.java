package com.devflow.task.dto;

import com.devflow.task.entity.TaskActivity;

import java.time.LocalDateTime;
import java.util.UUID;

public class TaskActivityResponse {

    private UUID id;
    private UUID taskId;
    private UUID userId;
    private String action;
    private String description;
    private String oldValue;
    private String newValue;
    private LocalDateTime createdAt;

    public TaskActivityResponse(TaskActivity activity) {
        this.id = activity.getId();
        this.taskId = activity.getTaskId();
        this.userId = activity.getUserId();
        this.action = activity.getAction();
        this.description = activity.getDescription();
        this.oldValue = activity.getOldValue();
        this.newValue = activity.getNewValue();
        this.createdAt = activity.getCreatedAt();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    public String getDescription() {
        return description;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}