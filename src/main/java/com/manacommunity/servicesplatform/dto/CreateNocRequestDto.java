package com.manacommunity.servicesplatform.dto;

import com.manacommunity.servicesplatform.domain.enums.NocType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNocRequestDto {
    private Long communityId;
    private Long applicantId;
    private String unitNumber;
    private NocType nocType;
    private LocalDate scheduledDate;
    private BigDecimal depositAmount;
    private Boolean liftProtectionInstalled;
    private String debrisManagementPlan;
}
