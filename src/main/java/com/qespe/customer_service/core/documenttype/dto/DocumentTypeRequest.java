package com.qespe.customer_service.core.documenttype.dto;

import com.qespe.customer_service.core.documenttype.domain.EntityType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DocumentTypeRequest(
        @NotBlank @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 10) String countryCode,
        @NotNull EntityType entityType,
        Boolean isActive
) {
}
