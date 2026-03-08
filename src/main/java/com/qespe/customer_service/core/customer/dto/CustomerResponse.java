package com.qespe.customer_service.core.customer.dto;

import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import java.util.UUID;

public record CustomerResponse(
        UUID id,
        UUID companyId,
        String customerCode,
        CustomerType customerType,
        String documentType,
        String documentNumber,
        String legalName,
        String tradeName,
        String email,
        String phone,
        String mobile,
        String countryCode,
        String state,
        String city,
        String district,
        String addressLine1,
        String addressLine2,
        String postalCode,
        String taxResponsibility,
        CustomerStatus status,
        boolean isGeneric,
        boolean isTaxpayer,
        String notes
) {
}
