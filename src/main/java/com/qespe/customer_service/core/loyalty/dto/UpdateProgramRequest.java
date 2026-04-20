package com.qespe.customer_service.core.loyalty.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record UpdateProgramRequest(
        @NotBlank String name,
        @NotNull @Positive BigDecimal pointsPerCurrency,
        @NotNull @Positive BigDecimal redemptionRate,
        @NotNull Integer minPointsRedeem,
        @NotNull Boolean active
) {
}
