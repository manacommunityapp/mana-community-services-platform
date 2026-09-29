package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import java.math.BigDecimal;

public record MoveLineRequest(
    Long productId,
    BigDecimal productQty,
    BigDecimal qtyDone
) {}

