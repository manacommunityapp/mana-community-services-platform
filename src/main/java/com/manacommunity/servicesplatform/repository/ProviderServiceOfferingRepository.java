package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.catalog.ProviderServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProviderServiceOfferingRepository extends JpaRepository<ProviderServiceOffering, Long> {
    List<ProviderServiceOffering> findByCategoryIdAndIsAvailableTrue(Long categoryId);
    List<ProviderServiceOffering> findByProviderId(Long providerId);
}
