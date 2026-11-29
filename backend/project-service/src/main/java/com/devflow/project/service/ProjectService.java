package com.devflow.project.service;

import com.devflow.project.client.OrganizationAccessResponse;
import com.devflow.project.client.OrganizationServiceClient;
import com.devflow.project.dto.CreateProjectRequest;
import com.devflow.project.dto.ProjectResponse;
import com.devflow.project.dto.UpdateProjectRequest;
import com.devflow.project.entity.Project;
import com.devflow.project.exception.ProjectAccessDeniedException;
import com.devflow.project.exception.ResourceNotFoundException;
import com.devflow.project.repository.ProjectRepository;

import feign.FeignException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final OrganizationServiceClient organizationServiceClient;

    public ProjectService(
            ProjectRepository projectRepository,
            OrganizationServiceClient organizationServiceClient) {
        this.projectRepository = projectRepository;
        this.organizationServiceClient = organizationServiceClient;
    }

    @Transactional
    public ProjectResponse createProject(
            CreateProjectRequest request,
            UUID createdBy) {

        UUID organizationId = request.getOrganizationId();

        OrganizationAccessResponse accessResponse;

        try {
            accessResponse = organizationServiceClient
                    .checkOrganizationAccess(organizationId);
        } catch (FeignException.Forbidden exception) {
            throw new ProjectAccessDeniedException(
                    "You are not allowed to access this organization"
            );
        }

        if (!accessResponse.isAccessAllowed()) {
            throw new ProjectAccessDeniedException(
                    "You are not a member of this organization"
            );
        }

        String projectName = request.getName().trim();

        if (projectRepository
				.existsByOrganizationIdAndNameIgnoreCaseAndStatus(
						organizationId,
						projectName,
						"ACTIVE")) {
					throw new IllegalArgumentException(
                    "A project with this name already exists in this organization"
            );
        }

        Project project = new Project();
        project.setOrganizationId(organizationId);
        project.setName(projectName);
        project.setDescription(request.getDescription());
        project.setCreatedBy(createdBy);

        Project savedProject = projectRepository.save(project);

        return new ProjectResponse(savedProject);
    }

    @Transactional(readOnly = true)
	public Page<ProjectResponse> getProjectsByOrganization(
			UUID organizationId,
			int page,
			int size,
			String sortBy,
			String direction,
			String search,
			String status,
			String role) {

		checkOrganizationAccess(organizationId);

		String normalizedStatus = status.toUpperCase();

		if (!normalizedStatus.equals("ACTIVE")
				&& !normalizedStatus.equals("DELETED")) {
			throw new IllegalArgumentException(
					"Status must be ACTIVE or DELETED"
			);
		}

		if (normalizedStatus.equals("DELETED")
				&& !"ADMIN".equalsIgnoreCase(role)) {
			throw new ProjectAccessDeniedException(
					"Only ADMIN users can view deleted projects"
			);
		}

		Sort sort = direction.equalsIgnoreCase("desc")
				? Sort.by(sortBy).descending()
				: Sort.by(sortBy).ascending();

		Pageable pageable = PageRequest.of(page, size, sort);

		Page<Project> projects;

		if (search == null || search.isBlank()) {
			projects = projectRepository.findByOrganizationIdAndStatus(
					organizationId,
					normalizedStatus,
					pageable
			);
		} else {
			projects = projectRepository
					.findByOrganizationIdAndStatusAndNameContainingIgnoreCase(
							organizationId,
							normalizedStatus,
							search.trim(),
							pageable
					);
		}

		return projects.map(ProjectResponse::new);
	}

    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(UUID projectId) {

        Project project = projectRepository.findByIdAndStatus(
                        projectId, "ACTIVE")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active project not found with id: " + projectId
                ));

        checkOrganizationAccess(project.getOrganizationId());

        return new ProjectResponse(project);
    }

    @Transactional
    public ProjectResponse updateProject(
            UUID projectId,
            UpdateProjectRequest request) {

        Project project = projectRepository.findByIdAndStatus(
                        projectId, "ACTIVE")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active project not found with id: " + projectId
                ));

        checkOrganizationAccess(project.getOrganizationId());

        String projectName = request.getName().trim();

		boolean duplicateExists =
				projectRepository
						.existsByOrganizationIdAndNameIgnoreCaseAndStatus(
								project.getOrganizationId(),
								projectName,
								"ACTIVE"
						);

        if (duplicateExists
                && !project.getName().equalsIgnoreCase(projectName)) {
            throw new IllegalArgumentException(
                    "A project with this name already exists in this organization"
            );
        }

        project.setName(projectName);
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);

        return new ProjectResponse(updatedProject);
    }

    @Transactional
    public void deleteProject(UUID projectId) {

        Project project = projectRepository.findByIdAndStatus(
                        projectId, "ACTIVE")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active project not found with id: " + projectId
                ));

        checkOrganizationAccess(project.getOrganizationId());

        project.setStatus("DELETED");

        projectRepository.save(project);
    }

    private void checkOrganizationAccess(UUID organizationId) {

        OrganizationAccessResponse accessResponse;

        try {
            accessResponse = organizationServiceClient
                    .checkOrganizationAccess(organizationId);
        } catch (FeignException.Forbidden exception) {
            throw new ProjectAccessDeniedException(
                    "You are not allowed to access this organization"
            );
        }

        if (!accessResponse.isAccessAllowed()) {
            throw new ProjectAccessDeniedException(
                    "You are not a member of this organization"
            );
        }
    }
}
