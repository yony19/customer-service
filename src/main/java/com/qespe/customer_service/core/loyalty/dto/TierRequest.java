package com.qespe.customer_service.core.loyalty.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TierRequest(
        @NotBlank String name,
        @NotNull Integer minPoints,
        @NotNull BigDecimal earnMultiplier,
        BigDecimal discountPercent,
        @NotNull Integer sortOrder
) {
}
