package com.devflow.task.service;

import com.devflow.task.client.ProjectResponse;
import com.devflow.task.client.ProjectServiceClient;
import com.devflow.task.dto.CreateCommentRequest;
import com.devflow.task.dto.TaskCommentResponse;
import com.devflow.task.entity.Task;
import com.devflow.task.entity.TaskComment;
import com.devflow.task.entity.TaskStatus;
import com.devflow.task.exception.ResourceNotFoundException;
import com.devflow.task.exception.TaskAccessDeniedException;
import com.devflow.task.repository.TaskCommentRepository;
import com.devflow.task.repository.TaskRepository;

import feign.FeignException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TaskCommentService {

    private final TaskRepository taskRepository;
    private final TaskCommentRepository commentRepository;
    private final ProjectServiceClient projectServiceClient;

    public TaskCommentService(
            TaskRepository taskRepository,
            TaskCommentRepository commentRepository,
            ProjectServiceClient projectServiceClient) {

        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.projectServiceClient = projectServiceClient;
    }

    @Transactional
    public TaskCommentResponse createComment(
            UUID taskId,
            CreateCommentRequest request,
            UUID userId) {

        Task task = getAccessibleTask(taskId);

        TaskComment comment = new TaskComment();
        comment.setTaskId(task.getId());
        comment.setUserId(userId);
        comment.setContent(request.getContent().trim());

        TaskComment savedComment = commentRepository.save(comment);

        return new TaskCommentResponse(savedComment);
    }

    @Transactional(readOnly = true)
    public Page<TaskCommentResponse> getComments(
            UUID taskId,
            Pageable pageable) {

        getAccessibleTask(taskId);

        return commentRepository
                .findByTaskIdOrderByCreatedAtDesc(taskId, pageable)
                .map(TaskCommentResponse::new);
    }

    private Task getAccessibleTask(UUID taskId) {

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
                    "Cannot access comments in an inactive project");
        }

        return task;
    }
}