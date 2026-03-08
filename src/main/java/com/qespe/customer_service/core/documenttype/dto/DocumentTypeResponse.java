package com.qespe.customer_service.core.documenttype.dto;

import com.qespe.customer_service.core.documenttype.domain.EntityType;

public record DocumentTypeResponse(
        String code,
        String name,
        String countryCode,
        EntityType entityType,
        boolean isActive
) {
}
