package com.qespe.customer_service.core.loyalty.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record EnrollRequest(
        @NotNull UUID customerId,
        @NotNull UUID programId
) {
}
