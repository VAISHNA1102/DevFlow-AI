
package com.devflow.organization.controller;

import com.devflow.organization.dto.AddOrganizationMemberRequest;
import com.devflow.organization.dto.OrganizationMemberResponse;
import com.devflow.organization.service.OrganizationMemberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/members")
public class OrganizationMemberController {

    private final OrganizationMemberService memberService;

    public OrganizationMemberController(
            OrganizationMemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationMemberResponse addMember(
            @PathVariable UUID organizationId,
            @Valid @RequestBody AddOrganizationMemberRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        UUID addedBy = UUID.fromString(jwt.getSubject());

        return memberService.addMember(
                organizationId,
                request,
                addedBy
        );
    }

    @GetMapping("/internal/validate/{userId}")
    public boolean validateMembership(
            @PathVariable UUID organizationId,
            @PathVariable UUID userId) {

        return memberService.isActiveMember(organizationId, userId);
    }
}
