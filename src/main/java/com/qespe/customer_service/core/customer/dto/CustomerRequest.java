package com.qespe.customer_service.core.customer.dto;

import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record CustomerRequest(
        @NotNull UUID companyId,
        @Size(max = 40) String customerCode,
        @NotNull CustomerType customerType,
        @Size(max = 20) String documentType,
        @Size(max = 30) String documentNumber,
        @NotBlank @Size(max = 200) String legalName,
        @Size(max = 200) String tradeName,
        @Size(max = 150) String email,
        @Size(max = 50) String phone,
        @Size(max = 50) String mobile,
        @Size(max = 10) String countryCode,
        @Size(max = 100) String state,
        @Size(max = 100) String city,
        @Size(max = 100) String district,
        @Size(max = 250) String addressLine1,
        @Size(max = 250) String addressLine2,
        @Size(max = 20) String postalCode,
        @Size(max = 50) String taxResponsibility,
        CustomerStatus status,
        Boolean isGeneric,
        Boolean isTaxpayer,
        String notes,
        UUID actorId
) {
}
