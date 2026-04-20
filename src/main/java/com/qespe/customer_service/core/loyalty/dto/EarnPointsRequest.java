package com.qespe.customer_service.core.loyalty.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;

public record EarnPointsRequest(
        @NotNull UUID customerId,
        @NotNull @Positive BigDecimal saleTotal,
        UUID ticketId
) {
}
