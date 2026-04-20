package com.qespe.customer_service.core.credit.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateReceivableRequest(
        @NotNull UUID companyId,
        @NotNull UUID customerId,
        UUID saleTicketId,
        @Size(max = 50) String ticketCode,
        @NotNull @Positive BigDecimal totalAmount,
        @NotNull LocalDate invoiceDate,
        @NotNull LocalDate dueDate,
        String notes
) {
}
