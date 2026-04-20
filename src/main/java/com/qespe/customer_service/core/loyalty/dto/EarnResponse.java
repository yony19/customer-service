package com.qespe.customer_service.core.loyalty.dto;

public record EarnResponse(
        int pointsEarned,
        int newBalance,
        String tierName,
        boolean tierUpgraded
) {
}
