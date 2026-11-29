package com.devflow.task.service;

import com.devflow.task.client.ProjectResponse;
import com.devflow.task.client.ProjectServiceClient;
import com.devflow.task.dto.TaskActivityResponse;
import com.devflow.task.entity.Task;
import com.devflow.task.entity.TaskActivity;
import com.devflow.task.entity.TaskStatus;
import com.devflow.task.exception.ResourceNotFoundException;
import com.devflow.task.exception.TaskAccessDeniedException;
import com.devflow.task.repository.TaskActivityRepository;
import com.devflow.task.repository.TaskRepository;

import feign.FeignException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TaskActivityService {

    private final TaskRepository taskRepository;
    private final TaskActivityRepository activityRepository;
    private final ProjectServiceClient projectServiceClient;

    public TaskActivityService(
            TaskRepository taskRepository,
            TaskActivityRepository activityRepository,
            ProjectServiceClient projectServiceClient) {

        this.taskRepository = taskRepository;
        this.activityRepository = activityRepository;
        this.projectServiceClient = projectServiceClient;
    }

    @Transactional
    public void recordActivity(
            UUID taskId,
            UUID userId,
            String action,
            String description,
            String oldValue,
            String newValue) {

        getAccessibleTask(taskId, false);

        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setUserId(userId);
        activity.setAction(action);
        activity.setDescription(description);
        activity.setOldValue(oldValue);
        activity.setNewValue(newValue);

        activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public Page<TaskActivityResponse> getActivities(
            UUID taskId,
            Pageable pageable) {

        getAccessibleTask(taskId, true);

        return activityRepository
                .findByTaskIdOrderByCreatedAtDesc(taskId, pageable)
                .map(TaskActivityResponse::new);
    }

    private Task getAccessibleTask(UUID taskId, boolean allowDeleted) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (!allowDeleted && task.getStatus() == TaskStatus.DELETED) {
            throw new ResourceNotFoundException("Task not found");
        }

        ProjectResponse project;

        try {
            project = projectServiceClient.getProjectById(
                    task.getProjectId());

        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Project not found");

        } catch (FeignException.Forbidden e) {
            throw new TaskAccessDeniedException(
                    "You do not have access to this task");

        } catch (FeignException.Unauthorized e) {
            throw new TaskAccessDeniedException(
                    "Authentication failed while accessing the project");
        }

        if (!"ACTIVE".equalsIgnoreCase(project.getStatus())) {
            throw new ResourceNotFoundException(
                    "Cannot access activity in an inactive project");
        }

        return task;
    }
    
}