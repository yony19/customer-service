package com.qespe.customer_service.core.credit.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReceivablePayment(
        UUID id,
        UUID receivableId,
        UUID companyId,
        LocalDate paymentDate,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        String reference,
        String notes,
        LocalDateTime createdAt,
        UUID createdBy
) {
}
