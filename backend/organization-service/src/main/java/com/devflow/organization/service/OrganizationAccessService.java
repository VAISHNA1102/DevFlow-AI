package com.devflow.organization.service;

import com.devflow.organization.dto.OrganizationAccessResponse;
import com.devflow.organization.entity.Organization;
import com.devflow.organization.repository.OrganizationMemberRepository;
import com.devflow.organization.repository.OrganizationRepository;
import com.devflow.organization.exception.OrganizationNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrganizationAccessService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;

    public OrganizationAccessService(
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public OrganizationAccessResponse checkAccess(
            UUID organizationId,
            UUID userId,
            String role) {

        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException(
                        "Organization not found with id: " + organizationId
                ));

        boolean accessAllowed = false;

        if ("ADMIN".equals(role)) {
            accessAllowed = organization.getCreatedBy().equals(userId);
        } else if ("DEVELOPER".equals(role)) {
            accessAllowed = memberRepository
                    .findByOrganizationIdAndUserId(organizationId, userId)
                    .filter(member -> "ACTIVE".equals(member.getStatus()))
                    .isPresent();
        }

        return new OrganizationAccessResponse(
                organizationId,
                userId,
                role,
                accessAllowed
        );
    }
}