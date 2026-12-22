package com.manacommunity.servicesplatform.dto;

import com.manacommunity.servicesplatform.domain.enums.ServiceDomainType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceDomainDto {
    private Long id;
    private Long communityId;
    private ServiceDomainType domainType;
    private String name;
    private String slug;
    private String icon;
    private String description;
    private Integer displayOrder;
    private Boolean active;
    private Boolean isFederated;
    private String targetMicroservice;
}
