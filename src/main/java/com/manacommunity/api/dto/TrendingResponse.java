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
public class TrendingResponse {
    private Long id;
    private String topic;
    private String topicType;
    private Integer postCount;
    private Integer engagementCount;
    private Double score;
}

