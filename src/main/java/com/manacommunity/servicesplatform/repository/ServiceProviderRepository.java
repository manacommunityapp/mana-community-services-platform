package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    List<ServiceProvider> findByCommunityIdAndVerificationStatusAndIsActiveTrue(Long communityId, VerificationStatus status);
    Optional<ServiceProvider> findByUserIdAndCommunityId(Long userId, Long communityId);
}
