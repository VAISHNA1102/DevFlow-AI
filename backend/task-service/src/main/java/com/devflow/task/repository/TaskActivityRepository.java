package com.devflow.task.repository;

import com.devflow.task.entity.TaskActivity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskActivityRepository
        extends JpaRepository<TaskActivity, UUID> {

    Page<TaskActivity> findByTaskIdOrderByCreatedAtDesc(
            UUID taskId,
            Pageable pageable
    );
}