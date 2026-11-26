package com.manacommunity.servicesplatform;

import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import com.manacommunity.servicesplatform.domain.catalog.ServiceDomain;
import com.manacommunity.servicesplatform.domain.catalog.ServiceProvider;
import com.manacommunity.servicesplatform.domain.enums.*;
import com.manacommunity.servicesplatform.domain.execution.WorkOrder;
import com.manacommunity.servicesplatform.domain.request.ServiceRequest;
import com.manacommunity.servicesplatform.dto.CreateServiceRequestDto;
import com.manacommunity.servicesplatform.repository.*;
import com.manacommunity.servicesplatform.service.ServiceCatalogService;
import com.manacommunity.servicesplatform.service.ServiceRequestLifecycleService;
import com.manacommunity.servicesplatform.service.federation.ServiceFederationDispatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UnifiedServicesPlatformTest {

    @Mock
    private ServiceRequestRepository requestRepository;
    @Mock
    private ServiceCategoryRepository categoryRepository;
    @Mock
    private ProviderServiceOfferingRepository offeringRepository;
    @Mock
    private ServiceProviderRepository providerRepository;
    @Mock
    private WorkOrderRepository workOrderRepository;
    @Mock
    private ServiceFederationDispatcher federationDispatcher;

    @InjectMocks
    private ServiceRequestLifecycleService lifecycleService;

    private ServiceDomain communityDomain;
    private ServiceDomain homeDomain;
    private ServiceCategory plumbingCategory;
    private ServiceProvider inHousePlumber;

    @BeforeEach
    void setUp() {
        communityDomain = ServiceDomain.builder()
                .id(1L)
                .name("Community Services")
                .domainType(ServiceDomainType.COMMUNITY_SERVICES)
                .slug("community-services")
                .isFederated(false)
                .build();

        homeDomain = ServiceDomain.builder()
                .id(2L)
                .name("Home Services")
                .domainType(ServiceDomainType.HOME_SERVICES)
                .slug("home-services")
                .isFederated(true)
                .targetMicroservice("mana-community-home-services")
                .build();

        plumbingCategory = ServiceCategory.builder()
                .id(10L)
                .domain(communityDomain)
                .name("Plumbing Maintenance")
                .slug("plumbing")
                .build();

        inHousePlumber = ServiceProvider.builder()
                .id(100L)
                .userId(50L)
                .communityId(1L)
                .providerType(ProviderType.SOCIETY_IN_HOUSE)
                .businessName("Society Maintenance Team")
                .verificationStatus(VerificationStatus.VERIFIED)
                .totalJobsCompleted(10)
                .build();
    }

    @Test
    @DisplayName("Test 1: Service Request creation and federation check for native domain")
    void testCreateServiceRequest_NativeDomain() {
        CreateServiceRequestDto dto = CreateServiceRequestDto.builder()
                .requesterId(20L)
                .communityId(1L)
                .unitNumber("Tower B-402")
                .categoryId(10L)
                .title("Leaking bathroom pipe")
                .description("Urgent pipe repair")
                .preferredDate(LocalDate.now().plusDays(1))
                .urgency(ServiceUrgency.HIGH)
                .build();

        when(categoryRepository.findById(10L)).thenReturn(Optional.of(plumbingCategory));
        when(federationDispatcher.routeServiceRequest(any(), any())).thenReturn(Map.of("routed", false, "action", "NATIVE_EXECUTION"));
        when(requestRepository.save(any(ServiceRequest.class))).thenAnswer(invocation -> {
            ServiceRequest req = invocation.getArgument(0);
            req.setId(1L);
            return req;
        });

        ServiceRequest created = lifecycleService.createServiceRequest(dto);

        assertNotNull(created);
        assertEquals(ServiceRequestStatus.SUBMITTED, created.getStatus());
        assertEquals("Tower B-402", created.getUnitNumber());
        assertEquals(ServiceUrgency.HIGH, created.getUrgency());
        verify(requestRepository, times(1)).save(any(ServiceRequest.class));
    }

    @Test
    @DisplayName("Test 2: Provider assignment creates active Work Order")
    void testAssignProviderAndCreateWorkOrder() {
        ServiceRequest req = ServiceRequest.builder()
                .id(1L)
                .requestNumber("REQ-1001")
                .communityId(1L)
                .requesterId(20L)
                .status(ServiceRequestStatus.SUBMITTED)
                .build();

        when(requestRepository.findById(1L)).thenReturn(Optional.of(req));
        when(providerRepository.findById(100L)).thenReturn(Optional.of(inHousePlumber));
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> {
            WorkOrder wo = invocation.getArgument(0);
            wo.setId(500L);
            return wo;
        });

        WorkOrder wo = lifecycleService.assignProviderAndCreateWorkOrder(1L, 100L);

        assertNotNull(wo);
        assertEquals(WorkOrderStatus.CREATED, wo.getStatus());
        assertEquals(ServiceRequestStatus.ASSIGNED, req.getStatus());
        verify(workOrderRepository, times(1)).save(any(WorkOrder.class));
        verify(requestRepository, times(1)).save(req);
    }

    @Test
    @DisplayName("Test 3: Dual Sign-off (Resident + Provider) completes Work Order and Service Request")
    void testCompleteWorkOrderWithSignoff() {
        ServiceRequest req = ServiceRequest.builder()
                .id(1L)
                .status(ServiceRequestStatus.IN_PROGRESS)
                .estimatedCost(BigDecimal.valueOf(250.00))
                .build();

        WorkOrder wo = WorkOrder.builder()
                .id(500L)
                .serviceRequest(req)
                .provider(inHousePlumber)
                .status(WorkOrderStatus.IN_PROGRESS)
                .residentSignoff(false)
                .providerSignoff(false)
                .build();

        when(workOrderRepository.findById(500L)).thenReturn(Optional.of(wo));
        when(workOrderRepository.save(any(WorkOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Step 1: Provider marks finished
        WorkOrder step1 = lifecycleService.completeWorkOrderWithSignoff(500L, 50L, false);
        assertTrue(step1.getProviderSignoff());
        assertFalse(step1.getResidentSignoff());
        assertEquals(WorkOrderStatus.WORK_FINISHED, step1.getStatus());

        // Step 2: Resident signs off OTP/confirmation
        WorkOrder step2 = lifecycleService.completeWorkOrderWithSignoff(500L, 20L, true);
        assertTrue(step2.getResidentSignoff());
        assertEquals(WorkOrderStatus.COMPLETED, step2.getStatus());
        assertEquals(ServiceRequestStatus.COMPLETED, req.getStatus());
        assertEquals(11, inHousePlumber.getTotalJobsCompleted()); // Counter incremented
    }

    @Test
    @DisplayName("Test 4: Service Federation Router resolves Home vs Vendor vs Professional vs Community")
    void testServiceFederationRouting() {
        ServiceFederationDispatcher dispatcher = new ServiceFederationDispatcher();
        CreateServiceRequestDto dto = CreateServiceRequestDto.builder().title("Daily Maid Cooking").build();

        Map<String, Object> homeRoute = dispatcher.routeServiceRequest(homeDomain, dto);
        assertTrue((Boolean) homeRoute.get("routed"));
        assertEquals("mana-community-home-services", homeRoute.get("targetService"));

        Map<String, Object> communityRoute = dispatcher.routeServiceRequest(communityDomain, dto);
        assertFalse((Boolean) communityRoute.get("routed"));
        assertEquals("mana-community-services-platform", communityRoute.get("targetService"));
    }
}
