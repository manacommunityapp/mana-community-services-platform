package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import java.math.BigDecimal;

public record ValidateLineRequest(
    Long productId,
    BigDecimal productQty,
    BigDecimal qtyDone
) {}

