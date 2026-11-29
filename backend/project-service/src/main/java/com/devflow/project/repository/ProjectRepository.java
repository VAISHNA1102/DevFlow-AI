package com.devflow.project.repository;

import com.devflow.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ProjectRepository extends JpaRepository<Project, UUID> {

    List<Project> findByOrganizationId(UUID organizationId);

    List<Project> findByCreatedBy(UUID createdBy);

    boolean existsByOrganizationIdAndNameIgnoreCaseAndStatus(
            UUID organizationId,
            String name,
            String status);

    Optional<Project> findByIdAndStatus(UUID id, String status);

    Page<Project> findByOrganizationIdAndStatus(
            UUID organizationId,
            String status,
            Pageable pageable);

    
    Page<Project> findByOrganizationIdAndStatusAndNameContainingIgnoreCase(
            UUID organizationId,
            String status,
            String name,
            Pageable pageable
);
}