package com.devflow.task.service;

import com.devflow.task.client.ProjectResponse;
import com.devflow.task.client.ProjectServiceClient;
import com.devflow.task.client.OrganizationServiceClient;
import com.devflow.task.dto.CreateTaskRequest;
import com.devflow.task.dto.TaskResponse;
import com.devflow.task.dto.UpdateTaskRequest;
import com.devflow.task.dto.CreateNotificationRequest;
import com.devflow.task.entity.Task;
import com.devflow.task.entity.TaskPriority;
import com.devflow.task.entity.TaskStatus;
import com.devflow.task.exception.ResourceNotFoundException;
import com.devflow.task.exception.TaskAccessDeniedException;
import com.devflow.task.repository.TaskRepository;
import com.devflow.task.service.TaskActivityService;

import feign.FeignException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import java.util.Objects;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectServiceClient projectServiceClient;
    private final OrganizationServiceClient organizationServiceClient;
    private final TaskActivityService taskActivityService;
    private final NotificationIntegrationService notificationIntegrationService;

    public TaskService(
            TaskRepository taskRepository,
            ProjectServiceClient projectServiceClient,
            OrganizationServiceClient organizationServiceClient,
            TaskActivityService taskActivityService,
            NotificationIntegrationService notificationIntegrationService) {

        this.taskRepository = taskRepository;
        this.projectServiceClient = projectServiceClient;
        this.organizationServiceClient = organizationServiceClient;
        this.taskActivityService = taskActivityService;
        this.notificationIntegrationService = notificationIntegrationService;
    }

    @Transactional
    public TaskResponse createTask(
            CreateTaskRequest request,
            UUID createdBy) {

        // Verify that the project exists and the user has access.
        ProjectResponse project;

        try {
            project = projectServiceClient.getProjectById(
                    request.getProjectId()
            );
        } catch (feign.FeignException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "Project not found"
            );
        } catch (feign.FeignException.Forbidden exception) {
            throw new TaskAccessDeniedException(
                    "You do not have access to this project"
            );
        } catch (feign.FeignException.Unauthorized exception) {
            throw new TaskAccessDeniedException(
                    "Authentication failed while accessing the project"
            );
        }

        if (!"ACTIVE".equalsIgnoreCase(project.getStatus())) {
            throw new ResourceNotFoundException(
                    "Cannot create tasks in an inactive project"
            );
        }

        validateAssignee(
                project.getOrganizationId(),
                request.getAssignedTo()
        );

        // Create the task.
        Task task = new Task();

        task.setProjectId(request.getProjectId());
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setCreatedBy(createdBy);
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.MEDIUM);
        task.setDueDate(request.getDueDate());
        task.setAssignedTo(request.getAssignedTo());

        // Save the task.
        Task savedTask = taskRepository.save(task);

        // Send notification to the assigned developer.
        if (savedTask.getAssignedTo() != null
                && !savedTask.getAssignedTo().equals(createdBy)) {

            notificationIntegrationService.sendNotification(
                    new CreateNotificationRequest(
                            savedTask.getAssignedTo(),
                            createdBy,
                            "TASK_ASSIGNED",
                            "New Task Assigned",
                            "You have been assigned a new task: "
                                    + savedTask.getTitle(),
                            project.getOrganizationId(),
                            savedTask.getProjectId(),
                            savedTask.getId()
                    )
            );
        }

        taskActivityService.recordActivity(
                savedTask.getId(),
                createdBy,
                "CREATED",
                "Task was created",
                null,
                savedTask.getTitle()
        );

        return new TaskResponse(savedTask);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(UUID taskId) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (task.getStatus() == TaskStatus.DELETED) {
            throw new ResourceNotFoundException("Task not found");
        }            

        try {
            projectServiceClient.getProjectById(task.getProjectId());

        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Project not found");

        } catch (FeignException.Forbidden e) {
            throw new TaskAccessDeniedException(
                    "You do not have access to this task");

        } catch (FeignException.Unauthorized e) {
            throw new TaskAccessDeniedException(
                    "Authentication failed while accessing the project");
        }

        return new TaskResponse(task);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasksByProject(
            UUID projectId,
            TaskStatus status,
            TaskPriority priority,
            String search,
            Pageable pageable) {

        try {
            projectServiceClient.getProjectById(projectId);

        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Project not found");

        } catch (FeignException.Forbidden e) {
            throw new TaskAccessDeniedException(
                    "You do not have access to this project");

        } catch (FeignException.Unauthorized e) {
            throw new TaskAccessDeniedException(
                    "Authentication failed while accessing the project");
        }

        String searchTerm = (search == null || search.isBlank())
                ? null
                : search.trim();

        Page<Task> tasks = taskRepository.searchTasks(
                projectId,
                status,
                priority,
                searchTerm,
                TaskStatus.DELETED,
                pageable
        );

        return tasks.map(TaskResponse::new);
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getMyTasks(
            UUID userId,
            Pageable pageable) {

        return taskRepository.findByAssignedToAndStatusNot(
                userId,
                TaskStatus.DELETED,
                pageable
        ).map(TaskResponse::new);
    }

    private void validateAssignee(UUID organizationId, UUID userId) {

        if (userId == null) {
            return;
        }

        Boolean isActiveMember;

        try {
            isActiveMember = organizationServiceClient.validateMembership(
                    organizationId,
                    userId
            );
        } catch (FeignException exception) {
            throw new TaskAccessDeniedException(
                    "Unable to validate the assigned developer"
            );
        }

        if (!Boolean.TRUE.equals(isActiveMember)) {
            throw new TaskAccessDeniedException(
                    "Assigned developer is not an active member of this organization"
            );
        }
    }

    @Transactional
    public TaskResponse updateTask(
            UUID taskId,
            UpdateTaskRequest request,
            UUID updatedBy) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        if (task.getStatus() == TaskStatus.DELETED) {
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
                    "Cannot update tasks in an inactive project");
        }

        if (request.getStatus() == TaskStatus.DELETED) {
            throw new IllegalArgumentException(
                    "Use the delete endpoint to delete a task");
        }

        validateAssignee(
                project.getOrganizationId(),
                request.getAssignedTo());

        // Capture previous values before updating.
        TaskStatus oldStatus = task.getStatus();
        UUID oldAssignee = task.getAssignedTo();

        String oldTitle = task.getTitle();
        String oldDescription = task.getDescription();
        TaskPriority oldPriority = task.getPriority();
        String oldDueDate = String.valueOf(task.getDueDate());

        // Update task fields.
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription());
        task.setAssignedTo(request.getAssignedTo());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        Task updatedTask = taskRepository.save(task);

        // Record status changes.
        if (oldStatus != updatedTask.getStatus()) {

            taskActivityService.recordActivity(
                    taskId,
                    updatedBy,
                    "STATUS_CHANGED",
                    "Task status was changed",
                    oldStatus.name(),
                    updatedTask.getStatus().name()
            );

            UUID assigneeId = updatedTask.getAssignedTo();

            if (assigneeId != null && !assigneeId.equals(updatedBy)) {

                notificationIntegrationService.sendNotification(
                        new CreateNotificationRequest(
                                assigneeId,
                                updatedBy,
                                "TASK_STATUS_CHANGED",
                                "Task Status Updated",
                                "The status of task '"
                                        + updatedTask.getTitle()
                                        + "' changed from "
                                        + oldStatus.name()
                                        + " to "
                                        + updatedTask.getStatus().name()
                                        + ".",
                                project.getOrganizationId(),
                                updatedTask.getProjectId(),
                                updatedTask.getId()
                        )
                );
            }
        }

        // Record assignment changes and notify the new assignee.
        if (!Objects.equals(oldAssignee, updatedTask.getAssignedTo())) {

            boolean assigned = updatedTask.getAssignedTo() != null;

            taskActivityService.recordActivity(
                    taskId,
                    updatedBy,
                    assigned ? "ASSIGNED" : "UNASSIGNED",
                    assigned
                            ? "Task was assigned to a developer"
                            : "Task assignment was removed",
                    String.valueOf(oldAssignee),
                    String.valueOf(updatedTask.getAssignedTo())
            );

            if (assigned && !updatedTask.getAssignedTo().equals(updatedBy)) {

                notificationIntegrationService.sendNotification(
                        new CreateNotificationRequest(
                                updatedTask.getAssignedTo(),
                                updatedBy,
                                "TASK_ASSIGNED",
                                "Task Assigned to You",
                                "You have been assigned a task: "
                                        + updatedTask.getTitle(),
                                project.getOrganizationId(),
                                updatedTask.getProjectId(),
                                updatedTask.getId()
                        )
                );
            }
        }

        // Record other field changes.
        boolean otherFieldsChanged =
                !Objects.equals(oldTitle, updatedTask.getTitle())
                || !Objects.equals(oldDescription, updatedTask.getDescription())
                || oldPriority != updatedTask.getPriority()
                || !Objects.equals(
                        oldDueDate,
                        String.valueOf(updatedTask.getDueDate()));

        if (otherFieldsChanged) {

            String oldValue =
                    "title=" + oldTitle
                    + ", priority=" + oldPriority
                    + ", description=" + oldDescription
                    + ", dueDate=" + oldDueDate;

            String newValue =
                    "title=" + updatedTask.getTitle()
                    + ", priority=" + updatedTask.getPriority()
                    + ", description=" + updatedTask.getDescription()
                    + ", dueDate=" + updatedTask.getDueDate();

            taskActivityService.recordActivity(
                    taskId,
                    updatedBy,
                    "UPDATED",
                    "Task details were updated",
                    oldValue,
                    newValue
            );
        }

        return new TaskResponse(updatedTask);
    }

    @Transactional
    public void deleteTask(UUID taskId, UUID deletedBy) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        ProjectResponse project;

        try {
            project = projectServiceClient.getProjectById(task.getProjectId());

        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Project not found");

        } catch (FeignException.Forbidden e) {
            throw new TaskAccessDeniedException(
                    "You do not have access to this task");

        } catch (FeignException.Unauthorized e) {
            throw new TaskAccessDeniedException("Authentication failed");
        }

        if (!"ACTIVE".equalsIgnoreCase(project.getStatus())) {
            throw new ResourceNotFoundException(
                    "Cannot delete tasks in an inactive project");
        }

        if (task.getStatus() == TaskStatus.DELETED) {
            throw new ResourceNotFoundException("Task is already deleted");
        }

        // Record activity before marking the task as deleted.
        taskActivityService.recordActivity(
                task.getId(),
                deletedBy,
                "DELETED",
                "Task was deleted",
                task.getTitle(),
                null
        );

        task.setStatus(TaskStatus.DELETED);
        taskRepository.save(task);
    }

}
