package com.qespe.customer_service.core.loyalty.dto;

import java.math.BigDecimal;

public record RedeemResponse(
        int pointsRedeemed,
        BigDecimal currencyValue,
        int remainingPoints
) {
}
