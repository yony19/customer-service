package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.credit.dto.ReceivablePaymentRow;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Los abonos de un rango — todos los clientes, no uno.
 *
 * El estado de cuenta por cliente ya existia y responde otra pregunta. Esto es
 * para el indice: en el dia de una bodega, un abono es dinero que entro sin que
 * hubiera una venta, y sin verlo el arqueo de la caja no cuadra con lo que
 * dicen los documentos.
 *
 * El nombre del cliente se une desde `customer`; `ticket_code` viene de la
 * cuenta por cobrar, que es la que sabe de que venta nacio la deuda.
 */
@Component
public class ReceivablePaymentFeedAdapter {

    @PersistenceContext
    private EntityManager em;

    public List<ReceivablePaymentRow> search(UUID companyId, LocalDate from, LocalDate to, int limit) {
        String sql = """
                SELECT
                    p.id,
                    ar.ticket_code,
                    p.payment_date,
                    ar.customer_id,
                    -- El nombre comercial primero: es como lo llama la bodega.
                    -- La razon social solo cuando no hay otro.
                    COALESCE(c.trade_name, c.legal_name),
                    p.amount,
                    p.payment_method,
                    p.reference
                FROM receivable_payment p
                JOIN account_receivable ar ON ar.id = p.receivable_id
                LEFT JOIN customer c ON c.id = ar.customer_id
                WHERE p.company_id = :companyId
                  AND p.payment_date >= :from
                  AND p.payment_date <= :to
                ORDER BY p.payment_date DESC, p.created_at DESC
                LIMIT :limit
                """;

        Query query = em.createNativeQuery(sql);
        query.setParameter("companyId", companyId);
        query.setParameter("from", from);
        query.setParameter("to", to);
        query.setParameter("limit", Math.max(1, limit));

        @SuppressWarnings("unchecked")
        List<Object[]> filas = query.getResultList();
        return filas.stream().map(ReceivablePaymentFeedAdapter::toRow).toList();
    }

    private static ReceivablePaymentRow toRow(Object[] r) {
        return new ReceivablePaymentRow(
                (UUID) r[0],
                (String) r[1],
                toLocalDate(r[2]),
                (UUID) r[3],
                (String) r[4],
                r[5] == null ? BigDecimal.ZERO : new BigDecimal(r[5].toString()),
                (String) r[6],
                (String) r[7]);
    }

    private static LocalDate toLocalDate(Object v) {
        if (v == null) return null;
        if (v instanceof Date d) return d.toLocalDate();
        if (v instanceof LocalDate d) return d;
        return null;
    }
}
