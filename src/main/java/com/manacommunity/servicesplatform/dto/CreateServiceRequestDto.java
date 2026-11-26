package com.manacommunity.servicesplatform.dto;

import com.manacommunity.servicesplatform.domain.enums.ServiceUrgency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateServiceRequestDto {
    private Long requesterId;
    private Long communityId;
    private String unitNumber;
    private Long categoryId;
    private Long offeringId;
    private String title;
    private String description;
    private LocalDate preferredDate;
    private String preferredTimeSlot;
    private ServiceUrgency urgency;
    private String customFieldValuesJson;
}
