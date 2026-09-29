package com.manacommunity.api.dto;

import com.manacommunity.common.enums.*;
import java.math.BigDecimal;

public record ScrapRequest(
    Long productId,
    Long locationId,
    BigDecimal quantity,
    String reason
) {}

