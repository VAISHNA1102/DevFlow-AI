package com.devflow.organization.controller;

import com.devflow.organization.dto.OrganizationAccessResponse;
import com.devflow.organization.service.OrganizationAccessService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationAccessController {

    private final OrganizationAccessService accessService;

    public OrganizationAccessController(
            OrganizationAccessService accessService) {
        this.accessService = accessService;
    }

    @GetMapping("/{organizationId}/access")
    public OrganizationAccessResponse checkAccess(
            @PathVariable UUID organizationId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID userId = UUID.fromString(jwt.getSubject());
        String role = jwt.getClaimAsString("role");

        return accessService.checkAccess(
                organizationId,
                userId,
                role
        );
    }
}