package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.catalog.ServiceDomain;
import com.manacommunity.servicesplatform.domain.enums.ServiceDomainType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceDomainRepository extends JpaRepository<ServiceDomain, Long> {
    List<ServiceDomain> findByCommunityIdOrCommunityIdIsNullAndActiveTrueOrderByDisplayOrderAsc(Long communityId);
    Optional<ServiceDomain> findBySlug(String slug);
    Optional<ServiceDomain> findByDomainType(ServiceDomainType domainType);
}
