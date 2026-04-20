package com.qespe.customer_service.core.loyalty.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoyaltyTransaction(
        UUID id,
        UUID accountId,
        TransactionType type,
        int points,
        int balanceAfter,
        UUID referenceId,
        String referenceType,
        String description,
        LocalDateTime createdAt,
        UUID createdBy
) {
}
