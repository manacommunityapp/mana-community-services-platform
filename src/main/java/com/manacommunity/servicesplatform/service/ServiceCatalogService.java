package com.manacommunity.servicesplatform.service;

import com.manacommunity.servicesplatform.domain.catalog.ProviderServiceOffering;
import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import com.manacommunity.servicesplatform.domain.catalog.ServiceDomain;
import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.ServiceDomainType;
import com.manacommunity.servicesplatform.repository.ProviderServiceOfferingRepository;
import com.manacommunity.servicesplatform.repository.ServiceCategoryRepository;
import com.manacommunity.servicesplatform.repository.ServiceDomainRepository;
import com.manacommunity.servicesplatform.repository.ServiceProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceCatalogService {

    private final ServiceDomainRepository domainRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final ServiceProviderRepository providerRepository;
    private final ProviderServiceOfferingRepository offeringRepository;

    @Transactional(readOnly = true)
    public List<ServiceDomain> getDomainsForCommunity(Long communityId) {
        return domainRepository.findByCommunityIdOrCommunityIdIsNullAndActiveTrueOrderByDisplayOrderAsc(communityId);
    }

    @Transactional(readOnly = true)
    public List<ServiceCategory> getCategoriesForDomain(Long domainId) {
        return categoryRepository.findByDomainIdAndActiveTrueOrderByDisplayOrderAsc(domainId);
    }

    @Transactional(readOnly = true)
    public List<ProviderServiceOffering> getOfferingsForCategory(Long categoryId) {
        return offeringRepository.findByCategoryIdAndIsAvailableTrue(categoryId);
    }

    @Transactional
    public ServiceDomain createDomain(ServiceDomain domain) {
        return domainRepository.save(domain);
    }

    @Transactional
    public ServiceCategory createCategory(ServiceCategory category) {
        return categoryRepository.save(category);
    }
}
