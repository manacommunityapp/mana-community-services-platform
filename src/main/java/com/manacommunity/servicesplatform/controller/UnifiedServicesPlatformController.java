package com.manacommunity.servicesplatform.controller;

import com.manacommunity.servicesplatform.domain.catalog.ProviderServiceOffering;
import com.manacommunity.servicesplatform.domain.catalog.ServiceCategory;
import com.manacommunity.servicesplatform.domain.catalog.ServiceDomain;
import com.manacommunity.servicesplatform.domain.community.CommunityFacilityTicket;
import com.manacommunity.servicesplatform.domain.community.SocietyNocRequest;
import com.manacommunity.servicesplatform.domain.execution.WorkOrder;
import com.manacommunity.servicesplatform.domain.request.ServiceRequest;
import com.manacommunity.servicesplatform.dto.CreateNocRequestDto;
import com.manacommunity.servicesplatform.dto.CreateServiceRequestDto;
import com.manacommunity.servicesplatform.dto.WorkOrderSignoffDto;
import com.manacommunity.servicesplatform.service.CommunityFacilityAndNocService;
import com.manacommunity.servicesplatform.service.ServiceCatalogService;
import com.manacommunity.servicesplatform.service.ServiceRequestLifecycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/services-platform")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UnifiedServicesPlatformController {

    private final ServiceCatalogService catalogService;
    private final ServiceRequestLifecycleService requestService;
    private final CommunityFacilityAndNocService communityService;

    // --- Catalog Endpoints ---
    @GetMapping("/domains")
    public ResponseEntity<List<ServiceDomain>> getDomains(@RequestParam(required = false, defaultValue = "1") Long communityId) {
        return ResponseEntity.ok(catalogService.getDomainsForCommunity(communityId));
    }

    @GetMapping("/domains/{domainId}/categories")
    public ResponseEntity<List<ServiceCategory>> getCategories(@PathVariable Long domainId) {
        return ResponseEntity.ok(catalogService.getCategoriesForDomain(domainId));
    }

    @GetMapping("/categories/{categoryId}/offerings")
    public ResponseEntity<List<ProviderServiceOffering>> getOfferings(@PathVariable Long categoryId) {
        return ResponseEntity.ok(catalogService.getOfferingsForCategory(categoryId));
    }

    // --- Service Requests & Work Orders ---
    @PostMapping("/requests")
    public ResponseEntity<ServiceRequest> createRequest(@RequestBody CreateServiceRequestDto dto) {
        return ResponseEntity.ok(requestService.createServiceRequest(dto));
    }

    @PostMapping("/requests/{requestId}/assign")
    public ResponseEntity<WorkOrder> assignProvider(@PathVariable Long requestId, @RequestParam Long providerId) {
        return ResponseEntity.ok(requestService.assignProviderAndCreateWorkOrder(requestId, providerId));
    }

    @PostMapping("/work-orders/signoff")
    public ResponseEntity<WorkOrder> signoffWorkOrder(@RequestBody WorkOrderSignoffDto dto) {
        return ResponseEntity.ok(requestService.completeWorkOrderWithSignoff(dto.getWorkOrderId(), dto.getUserId(), Boolean.TRUE.equals(dto.getIsResident())));
    }

    // --- Society Community Services & NOC ---
    @PostMapping("/community/noc")
    public ResponseEntity<SocietyNocRequest> createNoc(@RequestBody CreateNocRequestDto dto) {
        return ResponseEntity.ok(communityService.createNocRequest(dto));
    }

    @PostMapping("/community/noc/{nocId}/approve")
    public ResponseEntity<SocietyNocRequest> approveNoc(@PathVariable Long nocId, @RequestParam Long approverId) {
        return ResponseEntity.ok(communityService.approveNoc(nocId, approverId));
    }

    @PostMapping("/community/facility-ticket")
    public ResponseEntity<CommunityFacilityTicket> createTicket(@RequestBody CommunityFacilityTicket ticket) {
        return ResponseEntity.ok(communityService.createFacilityTicket(ticket));
    }

    @GetMapping("/community/facility-tickets")
    public ResponseEntity<List<CommunityFacilityTicket>> getTickets(@RequestParam Long communityId) {
        return ResponseEntity.ok(communityService.getTicketsForCommunity(communityId));
    }
}
