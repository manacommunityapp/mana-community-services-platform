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
public class GroupResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String coverImageUrl;
    private String iconUrl;
    private String groupType;
    private String category;
    private Integer memberCount;
    private Integer postCount;
    private Boolean requiresApproval;
    private Boolean allowMemberPosts;
    private String rules;
    private String tags;
    private Long createdById;
    private String createdByName;
    private Boolean isMember;
    private String memberRole;
    private String createdAt;
}

