package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    List<ServiceCategory> findByDomainIdAndActiveTrueOrderByDisplayOrderAsc(Long domainId);
    List<ServiceCategory> findByParentCategoryIdAndActiveTrue(Long parentId);
    Optional<ServiceCategory> findBySlug(String slug);
}
