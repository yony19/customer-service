package com.qespe.customer_service.core.customer.dto;

import java.util.UUID;

public record CustomerQuickSearchResponse(
        UUID id,
        String customerCode,
        String documentType,
        String documentNumber,
        String legalName,
        String tradeName
) {
}
