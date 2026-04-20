package com.qespe.customer_service.core.loyalty.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record LoyaltyProgram(
        UUID id,
        UUID companyId,
        String name,
        BigDecimal pointsPerCurrency,
        BigDecimal redemptionRate,
        int minPointsRedeem,
        boolean active,
        LocalDateTime createdAt,
        UUID createdBy
) {
}
