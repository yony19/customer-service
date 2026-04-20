package com.qespe.customer_service.core.loyalty.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String type,
        int points,
        int balanceAfter,
        UUID referenceId,
        String referenceType,
        String description,
        LocalDateTime createdAt
) {
}
