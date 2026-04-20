package com.qespe.customer_service.core.credit.dto;

import com.qespe.customer_service.core.credit.domain.CreditStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreditConfigRequest(
        @NotNull BigDecimal creditLimit,
        @NotNull @Min(0) Integer paymentTermsDays,
        @NotNull CreditStatus creditStatus
) {
}
