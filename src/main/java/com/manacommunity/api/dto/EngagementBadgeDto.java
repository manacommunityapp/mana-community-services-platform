package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementBadgeDto {
    private Long id;
    private String badgeType;
    private String title;
    private String description;
    private String icon;
    private Integer pointsValue;
    private String earnedAt;
}

