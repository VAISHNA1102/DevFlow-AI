package com.devflow.organization.service;

import com.devflow.organization.dto.CreateOrganizationRequest;
import com.devflow.organization.dto.OrganizationResponse;
import com.devflow.organization.entity.Organization;
import com.devflow.organization.repository.OrganizationRepository;
import com.devflow.organization.dto.UpdateOrganizationRequest;

import com.devflow.organization.exception.OrganizationAlreadyExistsException;
import com.devflow.organization.exception.OrganizationNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
// import java.util.Locale;
import java.util.UUID;

@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(
            OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public OrganizationResponse createOrganization(
            CreateOrganizationRequest request,
            UUID createdBy) {

        String organizationName = request.getName()
                .trim();

        if (organizationRepository.existsByNameIgnoreCase(
                organizationName)) {
            throw new OrganizationAlreadyExistsException(
                "An organization with this name already exists"
            );
        }

        Organization organization = new Organization();

        organization.setName(organizationName);
        organization.setDescription(request.getDescription());
        organization.setCreatedBy(createdBy);

        Organization savedOrganization =
                organizationRepository.save(organization);

        return mapToResponse(savedOrganization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        return organizationRepository.findAll()
                .stream()
                .map(organization -> new OrganizationResponse(
                        organization.getId(),
                        organization.getName(),
                        organization.getDescription(),
                        organization.getCreatedBy(),
                        organization.getStatus(),
                        organization.getCreatedAt(),
                        organization.getUpdatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(UUID id) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(
                                "Organization not found with id: " + id
                        )
                );

        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getDescription(),
                organization.getCreatedBy(),
                organization.getStatus(),
                organization.getCreatedAt(),
                organization.getUpdatedAt()
        );
    }

    @Transactional
    public OrganizationResponse updateOrganization(
            UUID id,
            UpdateOrganizationRequest request) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(
                                "Organization not found with id: " + id
                        )
                );

        String updatedName = request.getName().trim();

        if (!organization.getName().equalsIgnoreCase(updatedName)
                && organizationRepository.existsByNameIgnoreCase(updatedName)) {
            throw new OrganizationAlreadyExistsException(
                    "An organization with this name already exists"
            );
        }

        organization.setName(updatedName);
        organization.setDescription(request.getDescription());

        Organization updatedOrganization =
                organizationRepository.save(organization);

        return new OrganizationResponse(
                updatedOrganization.getId(),
                updatedOrganization.getName(),
                updatedOrganization.getDescription(),
                updatedOrganization.getCreatedBy(),
                updatedOrganization.getStatus(),
                updatedOrganization.getCreatedAt(),
                updatedOrganization.getUpdatedAt()
        );
    }

    @Transactional
    public void deleteOrganization(UUID id) {

        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() ->
                        new OrganizationNotFoundException(
                                "Organization not found with id: " + id
                        )
                );

        organizationRepository.delete(organization);
    }

    private OrganizationResponse mapToResponse(
            Organization organization) {

        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getDescription(),
                organization.getCreatedBy(),
                organization.getStatus(),
                organization.getCreatedAt(),
                organization.getUpdatedAt()
        );
    }
}