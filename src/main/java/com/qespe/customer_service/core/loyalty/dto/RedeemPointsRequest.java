package com.qespe.customer_service.core.loyalty.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record RedeemPointsRequest(
        @NotNull UUID customerId,
        @NotNull @Positive Integer points
) {
}
