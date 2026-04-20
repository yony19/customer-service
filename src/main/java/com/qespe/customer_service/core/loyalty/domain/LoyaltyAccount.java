package com.qespe.customer_service.core.loyalty.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoyaltyAccount(
        UUID id,
        UUID customerId,
        UUID programId,
        int currentPoints,
        int lifetimePoints,
        UUID currentTierId,
        LocalDateTime enrolledAt
) {
}
