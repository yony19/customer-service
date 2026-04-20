package com.qespe.customer_service.core.credit.port.in;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import com.qespe.customer_service.core.credit.dto.AgingReportResponse;
import com.qespe.customer_service.core.credit.dto.CreditConfigRequest;
import com.qespe.customer_service.core.credit.dto.CreateReceivableRequest;
import com.qespe.customer_service.core.credit.dto.CustomerCreditSummary;
import com.qespe.customer_service.core.credit.dto.CustomerStatementResponse;
import com.qespe.customer_service.core.credit.dto.RecordPaymentRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountReceivableUseCase {

    AccountReceivable createReceivable(CreateReceivableRequest request, UUID actorId);

    Page<AccountReceivable> findReceivables(UUID companyId, UUID customerId, ReceivableStatus status, Boolean overdue, Pageable pageable);

    AccountReceivable getById(UUID id);

    ReceivablePayment recordPayment(UUID receivableId, RecordPaymentRequest request, UUID actorId);

    CustomerStatementResponse getCustomerStatement(UUID customerId, LocalDate from, LocalDate to);

    AgingReportResponse getAgingReport(UUID companyId);

    CustomerCreditSummary getCustomerCreditSummary(UUID customerId);

    void updateCreditConfig(UUID customerId, CreditConfigRequest request, UUID actorId);

    boolean checkCreditAvailable(UUID customerId, BigDecimal amount);
}
