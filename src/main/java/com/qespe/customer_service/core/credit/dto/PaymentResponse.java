package com.qespe.customer_service.core.credit.dto;

import com.qespe.customer_service.core.credit.domain.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID receivableId,
        LocalDate paymentDate,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String reference,
        String notes,
        LocalDateTime createdAt
) {
}
