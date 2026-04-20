package com.qespe.customer_service.core.credit.dto;

import com.qespe.customer_service.core.credit.domain.CreditStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CustomerCreditSummary(
        UUID customerId,
        String customerName,
        CreditStatus creditStatus,
        BigDecimal creditLimit,
        BigDecimal creditBalance,
        BigDecimal availableCredit,
        BigDecimal overdueAmount,
        LocalDate oldestOverdueSince,
        int paymentTermsDays,
        int openReceivablesCount
) {
}
