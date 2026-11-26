package com.manacommunity.servicesplatform.service;

import com.manacommunity.servicesplatform.domain.catalog.ProviderServiceOffering;
import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.ServiceRequestStatus;
import com.manacommunity.servicesplatform.domain.enums.WorkOrderStatus;
import com.manacommunity.servicesplatform.domain.execution.WorkOrder;
import com.manacommunity.servicesplatform.domain.request.ServiceRequest;
import com.manacommunity.servicesplatform.dto.CreateServiceRequestDto;
import com.manacommunity.servicesplatform.repository.*;
import com.manacommunity.servicesplatform.service.federation.ServiceFederationDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServiceRequestLifecycleService {

    private final ServiceRequestRepository requestRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final ProviderServiceOfferingRepository offeringRepository;
    private final ServiceProviderRepository providerRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ServiceFederationDispatcher federationDispatcher;

    @Transactional
    public ServiceRequest createServiceRequest(CreateServiceRequestDto dto) {
        ServiceCategory category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + dto.getCategoryId()));

        // Check federation routing
        Map<String, Object> routing = federationDispatcher.routeServiceRequest(category.getDomain(), dto);

        String requestNum = "REQ-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        ProviderServiceOffering offering = null;
        BigDecimal estimatedCost = BigDecimal.ZERO;
        if (dto.getOfferingId() != null) {
            offering = offeringRepository.findById(dto.getOfferingId()).orElse(null);
            if (offering != null) {
                estimatedCost = offering.getBasePrice();
            }
        }

        ServiceRequest request = ServiceRequest.builder()
                .requestNumber(requestNum)
                .requesterId(dto.getRequesterId())
                .communityId(dto.getCommunityId())
                .unitNumber(dto.getUnitNumber())
                .category(category)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .preferredDate(dto.getPreferredDate())
                .preferredTimeSlot(dto.getPreferredTimeSlot())
                .urgency(dto.getUrgency() != null ? dto.getUrgency() : com.manacommunity.servicesplatform.domain.enums.ServiceUrgency.NORMAL)
                .status(ServiceRequestStatus.SUBMITTED)
                .assignedOffering(offering)
                .estimatedCost(estimatedCost)
                .customFieldValues(dto.getCustomFieldValuesJson())
                .build();

        return requestRepository.save(request);
    }

    @Transactional
    public WorkOrder assignProviderAndCreateWorkOrder(Long requestId, Long providerId) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found: " + requestId));
        
        ServiceProvider provider = providerRepository.findById(providerId)
                .orElseThrow(() -> new IllegalArgumentException("Provider not found: " + providerId));

        request.setAssignedProvider(provider);
        request.setStatus(ServiceRequestStatus.ASSIGNED);
        requestRepository.save(request);

        String woNum = "WO-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();

        WorkOrder workOrder = WorkOrder.builder()
                .workOrderNumber(woNum)
                .serviceRequest(request)
                .provider(provider)
                .communityId(request.getCommunityId())
                .scheduledStart(request.getPreferredDate() != null ? request.getPreferredDate().atStartOfDay() : LocalDateTime.now().plusDays(1))
                .status(WorkOrderStatus.CREATED)
                .build();

        return workOrderRepository.save(workOrder);
    }

    @Transactional
    public WorkOrder completeWorkOrderWithSignoff(Long workOrderId, Long userId, boolean isResident) {
        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Work order not found: " + workOrderId));

        if (isResident) {
            workOrder.setResidentSignoff(true);
            workOrder.setResidentSignoffAt(LocalDateTime.now());
        } else {
            workOrder.setProviderSignoff(true);
            workOrder.setProviderSignoffAt(LocalDateTime.now());
        }

        if (Boolean.TRUE.equals(workOrder.getResidentSignoff()) && Boolean.TRUE.equals(workOrder.getProviderSignoff())) {
            workOrder.setStatus(WorkOrderStatus.COMPLETED);
            workOrder.setActualEnd(LocalDateTime.now());
            
            ServiceRequest req = workOrder.getServiceRequest();
            req.setStatus(ServiceRequestStatus.COMPLETED);
            req.setActualCost(req.getEstimatedCost());
            requestRepository.save(req);
            
            // Increment completed jobs counter
            ServiceProvider provider = workOrder.getProvider();
            provider.setTotalJobsCompleted(provider.getTotalJobsCompleted() + 1);
            providerRepository.save(provider);
        } else {
            workOrder.setStatus(WorkOrderStatus.WORK_FINISHED);
        }

        return workOrderRepository.save(workOrder);
    }
}
