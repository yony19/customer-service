package com.qespe.customer_service.core.loyalty.dto;

import java.math.BigDecimal;
import java.util.List;

public record LoyaltyDashboardResponse(
        int totalMembers,
        long totalPointsOutstanding,
        BigDecimal pointsLiabilityCurrency,
        double redemptionRate,
        double avgPointsPerMember,
        List<TierBreakdown> tierBreakdown
) {
    public record TierBreakdown(
            String tierName,
            int memberCount,
            double percentage
    ) {
    }
}
