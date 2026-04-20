package com.qespe.customer_service.core.credit.dto;

import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ReceivableResponse(
        UUID id,
        UUID companyId,
        UUID customerId,
        String customerName,
        UUID saleTicketId,
        String ticketCode,
        LocalDate invoiceDate,
        LocalDate dueDate,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal balance,
        String currencyCode,
        ReceivableStatus status,
        int daysOverdue,
        String notes,
        LocalDateTime createdAt
) {
}
