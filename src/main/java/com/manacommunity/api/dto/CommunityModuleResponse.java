package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
public record CommunityModuleResponse(
    Long id,
    Long communityId,
    String moduleKey,
    String moduleLabel,
    Boolean isEnabled,
    Integer sortOrder
) {}

