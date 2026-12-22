package com.manacommunity.servicesplatform.service.federation;

import com.manacommunity.servicesplatform.domain.catalog.ServiceDomain;
import com.manacommunity.servicesplatform.domain.enums.ServiceDomainType;
import com.manacommunity.servicesplatform.dto.CreateServiceRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class ServiceFederationDispatcher {

    /**
     * Determines whether a request should be executed locally or routed to a dedicated domain microservice.
     */
    public Map<String, Object> routeServiceRequest(ServiceDomain domain, CreateServiceRequestDto requestDto) {
        Map<String, Object> result = new HashMap<>();
        
        if (domain.getDomainType() == ServiceDomainType.HOME_SERVICES) {
            log.info("Federating service request {} to mana-community-home-services", requestDto.getTitle());
            result.put("routed", true);
            result.put("targetService", "mana-community-home-services");
            result.put("endpoint", "/api/v1/home-services/bookings");
            result.put("action", "DELEGATED_TO_DOMESTIC_WORKER_ROSTER");
            return result;
        }
        
        if (domain.getDomainType() == ServiceDomainType.VENDOR_SERVICES) {
            log.info("Federating service request {} to mana-community-vendor", requestDto.getTitle());
            result.put("routed", true);
            result.put("targetService", "mana-community-vendor");
            result.put("endpoint", "/api/v1/vendor/bookings");
            result.put("action", "DELEGATED_TO_VMS_PROCUREMENT");
            return result;
        }

        if (domain.getDomainType() == ServiceDomainType.PROFESSIONAL_SERVICES) {
            log.info("Federating service request {} to mana-community-professional-network", requestDto.getTitle());
            result.put("routed", true);
            result.put("targetService", "mana-community-professional-network");
            result.put("endpoint", "/api/v1/professional/consultations");
            result.put("action", "DELEGATED_TO_PROFESSIONAL_NETWORK");
            return result;
        }

        // Native Execution in mana-community-services-platform
        log.info("Executing service request {} natively in mana-community-services-platform", requestDto.getTitle());
        result.put("routed", false);
        result.put("targetService", "mana-community-services-platform");
        result.put("action", "NATIVE_EXECUTION");
        return result;
    }
}
