package com.qespe.customer_service.core.credit.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Un ABONO, tal como aparece en el indice del mostrador.
 *
 * Hasta ahora los abonos solo se podian ver cliente por cliente, en su estado de
 * cuenta. Eso responde "cuanto me debe Rosa", pero no "que paso hoy" — y en el
 * indice del historial un abono es un movimiento mas: entro dinero, sin que
 * hubiera una venta ese dia.
 *
 * Comparte forma con `SaleMovementRow` de sales-service a proposito: son dos
 * servicios y dos bases, pero una sola pregunta.
 */
public record ReceivablePaymentRow(
        UUID id,
        /** El documento que se esta pagando, para poder rastrearlo. */
        String relatedCode,
        LocalDate occurredAt,
        UUID customerId,
        String counterpartName,
        BigDecimal amount,
        String paymentMethod,
        String reference
) {}
