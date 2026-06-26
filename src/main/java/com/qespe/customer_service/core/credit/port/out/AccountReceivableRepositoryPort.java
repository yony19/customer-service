package com.qespe.customer_service.core.credit.port.out;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountReceivableRepositoryPort {

    AccountReceivable save(AccountReceivable receivable);

    Optional<AccountReceivable> findById(UUID id);

    boolean existsBySaleTicketId(UUID saleTicketId);

    Page<AccountReceivable> findByFilters(UUID companyId, UUID customerId, ReceivableStatus status, Boolean overdue, Pageable pageable);

    List<AccountReceivable> findOpenByCustomerId(UUID customerId);

    List<AccountReceivable> findByCompanyIdAndStatusIn(UUID companyId, List<ReceivableStatus> statuses);

    List<AccountReceivable> findByCustomerIdAndDateRange(UUID customerId, LocalDate from, LocalDate to);

    BigDecimal sumOverdueBalanceByCustomerId(UUID customerId);

    Optional<LocalDate> findOldestOverdueDateByCustomerId(UUID customerId);

    int countOpenByCustomerId(UUID customerId);

    int markOverdue(LocalDate today);
}
