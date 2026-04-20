package com.qespe.customer_service.core.loyalty.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record LoyaltyTier(
        UUID id,
        UUID programId,
        String name,
        int minPoints,
        BigDecimal earnMultiplier,
        BigDecimal discountPercent,
        int sortOrder
) {
}
