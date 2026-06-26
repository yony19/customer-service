package com.qespe.customer_service.core.credit.usecase;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.CreditStatus;
import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import com.qespe.customer_service.core.credit.dto.AgingReportResponse;
import com.qespe.customer_service.core.credit.dto.CreditConfigRequest;
import com.qespe.customer_service.core.credit.dto.CreateReceivableRequest;
import com.qespe.customer_service.core.credit.dto.CustomerCreditSummary;
import com.qespe.customer_service.core.credit.dto.CustomerStatementResponse;
import com.qespe.customer_service.core.credit.dto.RecordPaymentRequest;
import com.qespe.customer_service.core.credit.port.in.AccountReceivableUseCase;
import com.qespe.customer_service.core.credit.port.out.AccountReceivableRepositoryPort;
import com.qespe.customer_service.core.credit.port.out.ReceivablePaymentRepositoryPort;
import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.port.out.CustomerRepositoryPort;
import com.qespe.customer_service.shared.exception.BadRequestException;
import com.qespe.customer_service.shared.exception.BusinessException;
import com.qespe.customer_service.shared.exception.NotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountReceivableService implements AccountReceivableUseCase {

    private static final Logger log = LoggerFactory.getLogger(AccountReceivableService.class);

    private final AccountReceivableRepositoryPort receivableRepo;
    private final ReceivablePaymentRepositoryPort paymentRepo;
    private final CustomerRepositoryPort customerRepo;

    public AccountReceivableService(
            AccountReceivableRepositoryPort receivableRepo,
            ReceivablePaymentRepositoryPort paymentRepo,
            CustomerRepositoryPort customerRepo
    ) {
        this.receivableRepo = receivableRepo;
        this.paymentRepo = paymentRepo;
        this.customerRepo = customerRepo;
    }

    @Override
    @Transactional
    public AccountReceivable createReceivable(CreateReceivableRequest request, UUID actorId) {
        if (request.companyId() == null) {
            throw new BadRequestException("companyId is required");
        }
        if (request.customerId() == null) {
            throw new BadRequestException("customerId is required");
        }
        if (request.totalAmount() == null || request.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("totalAmount must be positive");
        }
        if (request.dueDate().isBefore(request.invoiceDate())) {
            throw new BadRequestException("dueDate cannot be before invoiceDate");
        }

        Customer customer = findCustomerOrThrow(request.customerId());

        // Idempotency guard: avoid creating a duplicate active receivable for the same sale ticket
        if (request.saleTicketId() != null && receivableRepo.existsBySaleTicketId(request.saleTicketId())) {
            throw new BusinessException("An account receivable already exists for sale ticket: " + request.saleTicketId());
        }

        AccountReceivable receivable = new AccountReceivable(
                UUID.randomUUID(),
                request.companyId(),
                request.customerId(),
                request.saleTicketId(),
                request.ticketCode(),
                request.invoiceDate(),
                request.dueDate(),
                request.totalAmount(),
                BigDecimal.ZERO,
                request.totalAmount(),
                "PEN",
                ReceivableStatus.PENDING,
                request.notes(),
                LocalDateTime.now(),
                actorId,
                null,
                null
        );

        AccountReceivable saved = receivableRepo.save(receivable);
        log.info("Created receivable id={} for customer={} amount={}", saved.id(), request.customerId(), request.totalAmount());
        return saved;
    }

    @Override
    @Transactional
    public Page<AccountReceivable> findReceivables(UUID companyId, UUID customerId, ReceivableStatus status, Boolean overdue, Pageable pageable) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }
        // Auto-mark overdue before querying
        receivableRepo.markOverdue(LocalDate.now());
        return receivableRepo.findByFilters(companyId, customerId, status, overdue, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountReceivable getById(UUID id) {
        return receivableRepo.findById(id)
                .filter(ar -> ar.deletedAt() == null)
                .orElseThrow(() -> new NotFoundException("Account receivable not found: " + id));
    }

    @Override
    @Transactional
    public ReceivablePayment recordPayment(UUID receivableId, RecordPaymentRequest request, UUID actorId) {
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be positive");
        }

        AccountReceivable receivable = getById(receivableId);

        if (receivable.status() == ReceivableStatus.PAID) {
            throw new BusinessException("This receivable is already fully paid");
        }
        if (receivable.status() == ReceivableStatus.WRITTEN_OFF) {
            throw new BusinessException("Cannot record payment on a written-off receivable");
        }
        if (request.amount().compareTo(receivable.balance()) > 0) {
            throw new BadRequestException("Payment amount (" + request.amount() + ") exceeds outstanding balance (" + receivable.balance() + ")");
        }

        // Save payment
        ReceivablePayment payment = new ReceivablePayment(
                UUID.randomUUID(),
                receivableId,
                receivable.companyId(),
                request.paymentDate(),
                request.amount(),
                request.paymentMethod(),
                request.reference(),
                request.notes(),
                LocalDateTime.now(),
                actorId
        );
        ReceivablePayment savedPayment = paymentRepo.save(payment);

        // Update receivable balances
        BigDecimal newPaidAmount = receivable.paidAmount().add(request.amount());
        BigDecimal newBalance = receivable.totalAmount().subtract(newPaidAmount);
        ReceivableStatus newStatus = newBalance.compareTo(BigDecimal.ZERO) == 0
                ? ReceivableStatus.PAID
                : ReceivableStatus.PARTIAL;

        AccountReceivable updated = new AccountReceivable(
                receivable.id(),
                receivable.companyId(),
                receivable.customerId(),
                receivable.saleTicketId(),
                receivable.ticketCode(),
                receivable.invoiceDate(),
                receivable.dueDate(),
                receivable.totalAmount(),
                newPaidAmount,
                newBalance,
                receivable.currencyCode(),
                newStatus,
                receivable.notes(),
                receivable.createdAt(),
                receivable.createdBy(),
                LocalDateTime.now(),
                null
        );
        receivableRepo.save(updated);

        log.info("Recorded payment id={} amount={} on receivable={}, newBalance={}", savedPayment.id(), request.amount(), receivableId, newBalance);
        return savedPayment;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerStatementResponse getCustomerStatement(UUID customerId, LocalDate from, LocalDate to) {
        Customer customer = findCustomerOrThrow(customerId);

        LocalDate effectiveFrom = from != null ? from : LocalDate.now().minusYears(1);
        LocalDate effectiveTo = to != null ? to : LocalDate.now();

        List<AccountReceivable> receivables = receivableRepo.findByCustomerIdAndDateRange(customerId, effectiveFrom, effectiveTo);
        List<UUID> receivableIds = receivables.stream().map(AccountReceivable::id).toList();
        List<ReceivablePayment> payments = receivableIds.isEmpty() ? List.of() : paymentRepo.findByReceivableIds(receivableIds);

        // Build statement lines
        List<CustomerStatementResponse.StatementLine> lines = new ArrayList<>();

        for (AccountReceivable ar : receivables) {
            lines.add(new CustomerStatementResponse.StatementLine(
                    ar.invoiceDate(),
                    "INVOICE",
                    ar.ticketCode(),
                    ar.totalAmount(),
                    BigDecimal.ZERO,
                    BigDecimal.ZERO, // will be calculated below
                    ar.notes()
            ));
        }

        for (ReceivablePayment p : payments) {
            if (!p.paymentDate().isBefore(effectiveFrom) && !p.paymentDate().isAfter(effectiveTo)) {
                lines.add(new CustomerStatementResponse.StatementLine(
                        p.paymentDate(),
                        "PAYMENT",
                        p.reference(),
                        BigDecimal.ZERO,
                        p.amount(),
                        BigDecimal.ZERO,
                        p.notes()
                ));
            }
        }

        // Sort by date
        lines.sort(Comparator.comparing(CustomerStatementResponse.StatementLine::date));

        // Calculate running balance
        BigDecimal runningBalance = BigDecimal.ZERO;
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;
        List<CustomerStatementResponse.StatementLine> finalLines = new ArrayList<>();

        for (CustomerStatementResponse.StatementLine line : lines) {
            runningBalance = runningBalance.add(line.debit()).subtract(line.credit());
            totalDebit = totalDebit.add(line.debit());
            totalCredit = totalCredit.add(line.credit());
            finalLines.add(new CustomerStatementResponse.StatementLine(
                    line.date(),
                    line.type(),
                    line.documentCode(),
                    line.debit(),
                    line.credit(),
                    runningBalance,
                    line.notes()
            ));
        }

        return new CustomerStatementResponse(
                customerId,
                customer.legalName(),
                effectiveFrom,
                effectiveTo,
                totalDebit,
                totalCredit,
                runningBalance,
                finalLines
        );
    }

    @Override
    @Transactional
    public AgingReportResponse getAgingReport(UUID companyId) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }

        // Mark overdue before generating report
        receivableRepo.markOverdue(LocalDate.now());

        List<ReceivableStatus> openStatuses = List.of(ReceivableStatus.PENDING, ReceivableStatus.PARTIAL, ReceivableStatus.OVERDUE);
        List<AccountReceivable> openReceivables = receivableRepo.findByCompanyIdAndStatusIn(companyId, openStatuses);

        LocalDate today = LocalDate.now();
        Map<UUID, AgingBuckets> customerBucketsMap = new HashMap<>();
        Map<UUID, String> customerNames = new HashMap<>();

        BigDecimal totalCurrent = BigDecimal.ZERO;
        BigDecimal total1to30 = BigDecimal.ZERO;
        BigDecimal total31to60 = BigDecimal.ZERO;
        BigDecimal total61to90 = BigDecimal.ZERO;
        BigDecimal total90plus = BigDecimal.ZERO;

        for (AccountReceivable ar : openReceivables) {
            long daysOverdue = ChronoUnit.DAYS.between(ar.dueDate(), today);
            BigDecimal balance = ar.balance();

            AgingBuckets buckets = customerBucketsMap.computeIfAbsent(ar.customerId(), k -> new AgingBuckets());

            if (daysOverdue <= 0) {
                buckets.current = buckets.current.add(balance);
                totalCurrent = totalCurrent.add(balance);
            } else if (daysOverdue <= 30) {
                buckets.days1to30 = buckets.days1to30.add(balance);
                total1to30 = total1to30.add(balance);
            } else if (daysOverdue <= 60) {
                buckets.days31to60 = buckets.days31to60.add(balance);
                total31to60 = total31to60.add(balance);
            } else if (daysOverdue <= 90) {
                buckets.days61to90 = buckets.days61to90.add(balance);
                total61to90 = total61to90.add(balance);
            } else {
                buckets.days90plus = buckets.days90plus.add(balance);
                total90plus = total90plus.add(balance);
            }

            if (!customerNames.containsKey(ar.customerId())) {
                customerRepo.findById(ar.customerId()).ifPresent(c -> customerNames.put(ar.customerId(), c.legalName()));
            }
        }

        BigDecimal totalOutstanding = totalCurrent.add(total1to30).add(total31to60).add(total61to90).add(total90plus);

        List<AgingReportResponse.CustomerAgingLine> customerLines = customerBucketsMap.entrySet().stream()
                .map(entry -> {
                    AgingBuckets b = entry.getValue();
                    BigDecimal customerTotal = b.current.add(b.days1to30).add(b.days31to60).add(b.days61to90).add(b.days90plus);
                    return new AgingReportResponse.CustomerAgingLine(
                            entry.getKey(),
                            customerNames.getOrDefault(entry.getKey(), "Unknown"),
                            b.current, b.days1to30, b.days31to60, b.days61to90, b.days90plus,
                            customerTotal
                    );
                })
                .sorted(Comparator.comparing(AgingReportResponse.CustomerAgingLine::total).reversed())
                .toList();

        return new AgingReportResponse(
                companyId,
                totalOutstanding,
                totalCurrent,
                total1to30,
                total31to60,
                total61to90,
                total90plus,
                customerLines
        );
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerCreditSummary getCustomerCreditSummary(UUID customerId) {
        Customer customer = findCustomerOrThrow(customerId);

        BigDecimal creditLimit = customer.creditLimit() != null ? customer.creditLimit() : BigDecimal.ZERO;
        CreditStatus creditStatus = customer.creditStatus() != null ? CreditStatus.valueOf(customer.creditStatus()) : CreditStatus.NONE;
        int paymentTermsDays = customer.paymentTermsDays();

        // Calculate outstanding from open receivables
        List<AccountReceivable> openReceivables = receivableRepo.findOpenByCustomerId(customerId);
        BigDecimal outstandingBalance = openReceivables.stream()
                .map(AccountReceivable::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal overdueAmount = receivableRepo.sumOverdueBalanceByCustomerId(customerId);
        LocalDate oldestOverdue = receivableRepo.findOldestOverdueDateByCustomerId(customerId).orElse(null);
        int openCount = receivableRepo.countOpenByCustomerId(customerId);

        // Available credit = creditLimit - outstandingBalance
        BigDecimal availableCredit = creditLimit.subtract(outstandingBalance).max(BigDecimal.ZERO);

        return new CustomerCreditSummary(
                customerId,
                customer.legalName(),
                creditStatus,
                creditLimit,
                outstandingBalance,
                availableCredit,
                overdueAmount != null ? overdueAmount : BigDecimal.ZERO,
                oldestOverdue,
                paymentTermsDays,
                openCount
        );
    }

    @Override
    @Transactional
    public void updateCreditConfig(UUID customerId, CreditConfigRequest request, UUID actorId) {
        Customer customer = findCustomerOrThrow(customerId);
        if (request.creditLimit().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("creditLimit cannot be negative");
        }
        // The actual update is delegated to the customer repository
        // We need to update the credit fields on the customer entity
        customerRepo.updateCreditConfig(
                customerId,
                request.creditLimit(),
                request.paymentTermsDays(),
                request.creditStatus().name(),
                actorId
        );
        log.info("Updated credit config for customer={} limit={} terms={} status={}", customerId, request.creditLimit(), request.paymentTermsDays(), request.creditStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkCreditAvailable(UUID customerId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Amount must be positive");
        }

        CustomerCreditSummary summary = getCustomerCreditSummary(customerId);

        if (summary.creditStatus() != CreditStatus.APPROVED) {
            return false;
        }
        if (summary.creditLimit().compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return summary.availableCredit().compareTo(amount) >= 0;
    }

    private Customer findCustomerOrThrow(UUID customerId) {
        return customerRepo.findById(customerId)
                .filter(c -> c.deletedAt() == null)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId));
    }

    private static class AgingBuckets {
        BigDecimal current = BigDecimal.ZERO;
        BigDecimal days1to30 = BigDecimal.ZERO;
        BigDecimal days31to60 = BigDecimal.ZERO;
        BigDecimal days61to90 = BigDecimal.ZERO;
        BigDecimal days90plus = BigDecimal.ZERO;
    }
}
