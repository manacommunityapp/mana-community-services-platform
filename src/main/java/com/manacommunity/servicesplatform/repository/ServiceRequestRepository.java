package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.enums.ServiceRequestStatus;
import com.manacommunity.servicesplatform.domain.request.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {
    List<ServiceRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);
    List<ServiceRequest> findByCommunityIdAndStatusOrderByCreatedAtDesc(Long communityId, ServiceRequestStatus status);
    Optional<ServiceRequest> findByRequestNumber(String requestNumber);
}
