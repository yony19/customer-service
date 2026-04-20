package com.qespe.customer_service.core.credit.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CustomerStatementResponse(
        UUID customerId,
        String customerName,
        LocalDate from,
        LocalDate to,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        BigDecimal closingBalance,
        List<StatementLine> lines
) {
    public record StatementLine(
            LocalDate date,
            String type,
            String documentCode,
            BigDecimal debit,
            BigDecimal credit,
            BigDecimal runningBalance,
            String notes
    ) {
    }
}
