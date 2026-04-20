package com.qespe.customer_service.core.customer.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record Customer(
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
        String notes,
        BigDecimal creditLimit,
        BigDecimal creditBalance,
        String creditStatus,
        int paymentTermsDays,
        UUID creditApprovedBy,
        LocalDateTime creditApprovedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime deletedAt,
        UUID createdBy,
        UUID updatedBy,
        UUID deletedBy
) {
}
