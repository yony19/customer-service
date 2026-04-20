package com.qespe.customer_service.core.loyalty.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID customerId,
        String customerName,
        UUID programId,
        int currentPoints,
        int lifetimePoints,
        String currentTierName,
        LocalDateTime enrolledAt
) {
}
