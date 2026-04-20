package com.qespe.customer_service.core.credit.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AgingReportResponse(
        UUID companyId,
        BigDecimal totalOutstanding,
        BigDecimal currentAmount,
        BigDecimal days1to30,
        BigDecimal days31to60,
        BigDecimal days61to90,
        BigDecimal days90plus,
        List<CustomerAgingLine> customers
) {
    public record CustomerAgingLine(
            UUID customerId,
            String customerName,
            BigDecimal currentAmount,
            BigDecimal days1to30,
            BigDecimal days31to60,
            BigDecimal days61to90,
            BigDecimal days90plus,
            BigDecimal total
    ) {
    }
}
