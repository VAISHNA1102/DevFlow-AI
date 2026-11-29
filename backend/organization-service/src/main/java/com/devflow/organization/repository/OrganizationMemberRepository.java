
package com.devflow.organization.repository;

import com.devflow.organization.entity.OrganizationMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberRepository
        extends JpaRepository<OrganizationMember, UUID> {

    boolean existsByOrganizationIdAndUserId(
            UUID organizationId,
            UUID userId
    );

    List<OrganizationMember> findByOrganizationIdAndStatus(
            UUID organizationId,
            String status
    );

    Optional<OrganizationMember> findByOrganizationIdAndUserId(
            UUID organizationId,
            UUID userId
    );

    boolean existsByOrganizationIdAndUserIdAndStatus(
			UUID organizationId,
			UUID userId,
			String status
	);
}
