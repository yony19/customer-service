package com.qespe.customer_service.core.customer.dto;

import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import java.util.UUID;

public record CustomerListItemResponse(
        UUID id,
        String customerCode,
        CustomerType customerType,
        String documentType,
        String documentNumber,
        String legalName,
        String tradeName,
        CustomerStatus status,
        boolean isGeneric
) {
}
