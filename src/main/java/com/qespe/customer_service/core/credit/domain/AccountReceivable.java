package com.qespe.customer_service.core.credit.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AccountReceivable(
        UUID id,
        UUID companyId,
        UUID customerId,
        UUID saleTicketId,
        String ticketCode,
        LocalDate invoiceDate,
        LocalDate dueDate,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal balance,
        String currencyCode,
        ReceivableStatus status,
        String notes,
        LocalDateTime createdAt,
        UUID createdBy,
        LocalDateTime updatedAt,
        LocalDateTime deletedAt
) {
}
