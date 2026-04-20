package com.qespe.customer_service.core.loyalty.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TierResponse(
        UUID id,
        UUID programId,
        String name,
        int minPoints,
        BigDecimal earnMultiplier,
        BigDecimal discountPercent,
        int sortOrder
) {
}
