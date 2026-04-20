package com.qespe.customer_service.core.credit.dto;

import com.qespe.customer_service.core.credit.domain.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordPaymentRequest(
        @NotNull @Positive BigDecimal amount,
        @NotNull PaymentMethod paymentMethod,
        @NotNull LocalDate paymentDate,
        @Size(max = 100) String reference,
        String notes
) {
}
