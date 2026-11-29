package com.devflow.task.repository;

import com.devflow.task.entity.Task;
import com.devflow.task.entity.TaskStatus;
import com.devflow.task.entity.TaskPriority;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    Page<Task> findByProjectId(UUID projectId, Pageable pageable);

    Page<Task> findByAssignedTo(UUID assignedTo, Pageable pageable);

    Page<Task> findByProjectIdAndStatus(
            UUID projectId,
            TaskStatus status,
            Pageable pageable
    );

    Page<Task> findByProjectIdAndTitleContainingIgnoreCase(
            UUID projectId,
            String title,
            Pageable pageable
    );

    boolean existsByProjectIdAndTitleIgnoreCase(
            UUID projectId,
            String title
    );

    Optional<Task> findByIdAndProjectId(UUID id, UUID projectId);

    Page<Task> findByProjectIdAndStatusNot(
            UUID projectId,
            TaskStatus status,
            Pageable pageable
    );

    Page<Task> findByAssignedToAndStatusNot(
            UUID assignedTo,
            TaskStatus status,
            Pageable pageable
    );

    Page<Task> findByProjectIdAndStatusAndPriorityAndStatusNot(
            UUID projectId,
            TaskStatus status,
            TaskPriority priority,
            TaskStatus excludedStatus,
            Pageable pageable
    );

    Page<Task> findByProjectIdAndPriorityAndStatusNot(
            UUID projectId,
            TaskPriority priority,
            TaskStatus excludedStatus,
            Pageable pageable
    );

    Page<Task> findByProjectIdAndStatusAndStatusNot(
            UUID projectId,
            TaskStatus status,
            TaskStatus excludedStatus,
            Pageable pageable
    );

    @Query("""
        SELECT t FROM Task t
        WHERE t.projectId = :projectId
        AND t.status <> :excludedStatus
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        AND (
            :search IS NULL
            OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<Task> searchTasks(
            @Param("projectId") UUID projectId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("search") String search,
            @Param("excludedStatus") TaskStatus excludedStatus,
            Pageable pageable
    );
}
