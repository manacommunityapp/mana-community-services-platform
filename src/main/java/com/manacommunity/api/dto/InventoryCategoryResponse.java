package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
public record InventoryCategoryResponse(
    Long id,
    String name,
    Long parentId
) {}

