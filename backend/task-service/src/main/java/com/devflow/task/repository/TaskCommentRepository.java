package com.devflow.task.repository;

import com.devflow.task.entity.TaskComment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskCommentRepository
        extends JpaRepository<TaskComment, UUID> {

    Page<TaskComment> findByTaskIdOrderByCreatedAtDesc(
            UUID taskId,
            Pageable pageable
    );
}