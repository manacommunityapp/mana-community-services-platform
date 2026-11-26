package com.manacommunity.servicesplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderSignoffDto {
    private Long workOrderId;
    private Long userId;
    private Boolean isResident;
    private String otpOrSignature;
    private String feedbackNotes;
    private Integer rating;
}
