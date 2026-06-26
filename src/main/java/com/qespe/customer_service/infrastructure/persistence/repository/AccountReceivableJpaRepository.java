package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import com.qespe.customer_service.infrastructure.persistence.entity.AccountReceivableEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountReceivableJpaRepository extends JpaRepository<AccountReceivableEntity, UUID>, JpaSpecificationExecutor<AccountReceivableEntity> {

    boolean existsBySaleTicketIdAndDeletedAtIsNull(UUID saleTicketId);

    List<AccountReceivableEntity> findByCustomerIdAndStatusInAndDeletedAtIsNull(UUID customerId, List<ReceivableStatus> statuses);

    List<AccountReceivableEntity> findByCompanyIdAndStatusInAndDeletedAtIsNull(UUID companyId, List<ReceivableStatus> statuses);

    @Query("""
            SELECT ar FROM AccountReceivableEntity ar
            WHERE ar.customerId = :customerId
              AND ar.deletedAt IS NULL
              AND ar.invoiceDate >= :fromDate
              AND ar.invoiceDate <= :toDate
            ORDER BY ar.invoiceDate ASC
            """)
    List<AccountReceivableEntity> findByCustomerIdAndDateRange(
            @Param("customerId") UUID customerId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate
    );

    @Query(value = """
            SELECT COALESCE(SUM(ar.balance), 0) FROM account_receivable ar
            WHERE ar.customer_id = :customerId
              AND ar.status = 'OVERDUE'
              AND ar.deleted_at IS NULL
            """, nativeQuery = true)
    BigDecimal sumOverdueBalanceByCustomerId(@Param("customerId") UUID customerId);

    @Query(value = """
            SELECT MIN(ar.due_date) FROM account_receivable ar
            WHERE ar.customer_id = :customerId
              AND ar.status = 'OVERDUE'
              AND ar.deleted_at IS NULL
            """, nativeQuery = true)
    Optional<LocalDate> findOldestOverdueDateByCustomerId(@Param("customerId") UUID customerId);

    @Query(value = """
            SELECT COUNT(*) FROM account_receivable ar
            WHERE ar.customer_id = :customerId
              AND ar.status IN ('PENDING', 'PARTIAL', 'OVERDUE')
              AND ar.deleted_at IS NULL
            """, nativeQuery = true)
    int countOpenByCustomerId(@Param("customerId") UUID customerId);

    @Modifying
    @Query(value = """
            UPDATE account_receivable
            SET status = 'OVERDUE', updated_at = NOW()
            WHERE due_date < :today
              AND status IN ('PENDING', 'PARTIAL')
              AND deleted_at IS NULL
            """, nativeQuery = true)
    int markOverdue(@Param("today") LocalDate today);
}
