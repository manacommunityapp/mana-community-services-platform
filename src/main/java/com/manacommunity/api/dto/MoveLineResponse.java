package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import java.math.BigDecimal;

public record MoveLineResponse(
    Long id,
    Long productId,
    String productName,
    BigDecimal productQty,
    BigDecimal qtyDone
) {}

