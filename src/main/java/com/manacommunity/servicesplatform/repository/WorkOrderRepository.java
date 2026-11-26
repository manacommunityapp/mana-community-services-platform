package com.manacommunity.servicesplatform.repository;

import com.manacommunity.servicesplatform.domain.enums.WorkOrderStatus;
import com.manacommunity.servicesplatform.domain.execution.WorkOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    Optional<WorkOrder> findByServiceRequestId(Long serviceRequestId);
    Optional<WorkOrder> findByWorkOrderNumber(String workOrderNumber);
    List<WorkOrder> findByProviderIdAndStatus(Long providerId, WorkOrderStatus status);
}
