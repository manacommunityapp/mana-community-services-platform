package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
public record InventoryLocationResponse(
    Long id,
    String completeName,
    String usage,
    String barcode,
    Long warehouseId
) {}

