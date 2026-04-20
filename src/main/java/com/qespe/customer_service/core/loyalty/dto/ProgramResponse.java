package com.qespe.customer_service.core.loyalty.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ProgramResponse(
        UUID id,
        UUID companyId,
        String name,
        BigDecimal pointsPerCurrency,
        BigDecimal redemptionRate,
        int minPointsRedeem,
        boolean active,
        LocalDateTime createdAt,
        List<TierResponse> tiers
) {
}
