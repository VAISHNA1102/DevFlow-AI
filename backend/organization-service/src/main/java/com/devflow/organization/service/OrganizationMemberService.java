
package com.devflow.organization.service;

import com.devflow.organization.client.AuthServiceClient;
import com.devflow.organization.dto.AddOrganizationMemberRequest;
import com.devflow.organization.dto.OrganizationMemberResponse;
import com.devflow.organization.dto.UserValidationResponse;
import com.devflow.organization.dto.CreateNotificationRequest;
import com.devflow.organization.entity.OrganizationMember;
import com.devflow.organization.exception.OrganizationNotFoundException;
import com.devflow.organization.exception.UserNotFoundException;
import com.devflow.organization.exception.InvalidOrganizationMemberException;
import com.devflow.organization.repository.OrganizationMemberRepository;
import com.devflow.organization.repository.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OrganizationMemberService {

    private final OrganizationMemberRepository memberRepository;
    private final OrganizationRepository organizationRepository;
    private final AuthServiceClient authServiceClient;
    private final NotificationIntegrationService notificationIntegrationService;

    public OrganizationMemberService(
            OrganizationMemberRepository memberRepository,
            OrganizationRepository organizationRepository,
            AuthServiceClient authServiceClient,
            NotificationIntegrationService notificationIntegrationService) {

        this.memberRepository = memberRepository;
        this.organizationRepository = organizationRepository;
        this.authServiceClient = authServiceClient;
        this.notificationIntegrationService = notificationIntegrationService;
    }

    @Transactional
    public OrganizationMemberResponse addMember(
            UUID organizationId,
            AddOrganizationMemberRequest request,
            UUID addedBy) {

        // 1. Check whether the organization exists.
        if (!organizationRepository.existsById(organizationId)) {
            throw new OrganizationNotFoundException(
                    "Organization not found with id: " + organizationId
            );
        }

        // 2. Check whether the user is already a member.
        if (memberRepository.existsByOrganizationIdAndUserId(
                organizationId, request.getUserId())) {
            throw new IllegalArgumentException(
                    "User is already a member of this organization"
            );
        }

        // 3. Ask Auth Service to validate the user.
        UserValidationResponse user;

        try {
            user = authServiceClient.validateUser(request.getUserId());
        } catch (feign.FeignException.NotFound exception) {
            throw new UserNotFoundException(
                    "User not found with id: " + request.getUserId()
            );
        }

        // 4. Allow only ACTIVE DEVELOPER accounts.
        if (!"DEVELOPER".equals(user.getRole())) {
            throw new InvalidOrganizationMemberException(
                    "Only DEVELOPER users can join an organization"
            );
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new InvalidOrganizationMemberException(
                    "Only ACTIVE users can join an organization"
            );
        }

        // 5. Save the membership.
        OrganizationMember member = new OrganizationMember();
        member.setOrganizationId(organizationId);
        member.setUserId(request.getUserId());
        member.setAddedBy(addedBy);
        member.setStatus("ACTIVE");

        OrganizationMember savedMember =
                memberRepository.save(member);

        // Notify the newly added organization member.
        if (!request.getUserId().equals(addedBy)) {

            notificationIntegrationService.sendNotification(
                    new CreateNotificationRequest(
                            request.getUserId(),
                            addedBy,
                            "ORGANIZATION_MEMBER_ADDED",
                            "Added to an Organization",
                            "You have been added to a new organization.",
                            organizationId,
                            null,
                            null
                    )
            );
        }

        return new OrganizationMemberResponse(
                savedMember.getId(),
                savedMember.getOrganizationId(),
                savedMember.getUserId(),
                savedMember.getStatus(),
                savedMember.getAddedBy(),
                savedMember.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public boolean isActiveMember(UUID organizationId, UUID userId) {

        return memberRepository
                .existsByOrganizationIdAndUserIdAndStatus(
                        organizationId,
                        userId,
                        "ACTIVE"
                );
    }
}
