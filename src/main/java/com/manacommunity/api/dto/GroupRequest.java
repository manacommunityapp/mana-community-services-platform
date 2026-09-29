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
public class GroupRequest {
    private String name;
    private String description;
    private String groupType;
    private String category;
    private String coverImageUrl;
    private String iconUrl;
    private Boolean requiresApproval;
    private String rules;
    private String tags;
}

