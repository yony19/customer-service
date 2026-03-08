package com.qespe.customer_service.core.documenttype.domain;

import java.time.LocalDateTime;

public record DocumentType(
        String code,
        String name,
        String countryCode,
        EntityType entityType,
        boolean isActive,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
