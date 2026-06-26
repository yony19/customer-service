package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.ReceivableStatus;
import com.qespe.customer_service.core.credit.port.out.AccountReceivableRepositoryPort;
import com.qespe.customer_service.infrastructure.mapper.AccountReceivablePersistenceMapper;
import com.qespe.customer_service.infrastructure.persistence.entity.AccountReceivableEntity;
import com.qespe.customer_service.infrastructure.persistence.repository.AccountReceivableJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class AccountReceivableRepositoryAdapter implements AccountReceivableRepositoryPort {

    private final AccountReceivableJpaRepository jpaRepository;
    private final AccountReceivablePersistenceMapper mapper;

    public AccountReceivableRepositoryAdapter(
            AccountReceivableJpaRepository jpaRepository,
            AccountReceivablePersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public AccountReceivable save(AccountReceivable receivable) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(receivable)));
    }

    @Override
    public Optional<AccountReceivable> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsBySaleTicketId(UUID saleTicketId) {
        return jpaRepository.existsBySaleTicketIdAndDeletedAtIsNull(saleTicketId);
    }

    @Override
    public Page<AccountReceivable> findByFilters(UUID companyId, UUID customerId, ReceivableStatus status, Boolean overdue, Pageable pageable) {
        Specification<AccountReceivableEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            predicates = cb.and(predicates, cb.equal(root.get("companyId"), companyId));
            predicates = cb.and(predicates, cb.isNull(root.get("deletedAt")));

            if (customerId != null) {
                predicates = cb.and(predicates, cb.equal(root.get("customerId"), customerId));
            }
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (Boolean.TRUE.equals(overdue)) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), ReceivableStatus.OVERDUE));
            }
            return predicates;
        };
        return jpaRepository.findAll(spec, pageable).map(mapper::toDomain);
    }

    @Override
    public List<AccountReceivable> findOpenByCustomerId(UUID customerId) {
        List<ReceivableStatus> openStatuses = List.of(ReceivableStatus.PENDING, ReceivableStatus.PARTIAL, ReceivableStatus.OVERDUE);
        return jpaRepository.findByCustomerIdAndStatusInAndDeletedAtIsNull(customerId, openStatuses)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<AccountReceivable> findByCompanyIdAndStatusIn(UUID companyId, List<ReceivableStatus> statuses) {
        return jpaRepository.findByCompanyIdAndStatusInAndDeletedAtIsNull(companyId, statuses)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<AccountReceivable> findByCustomerIdAndDateRange(UUID customerId, LocalDate from, LocalDate to) {
        return jpaRepository.findByCustomerIdAndDateRange(customerId, from, to)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public BigDecimal sumOverdueBalanceByCustomerId(UUID customerId) {
        return jpaRepository.sumOverdueBalanceByCustomerId(customerId);
    }

    @Override
    public Optional<LocalDate> findOldestOverdueDateByCustomerId(UUID customerId) {
        return jpaRepository.findOldestOverdueDateByCustomerId(customerId);
    }

    @Override
    public int countOpenByCustomerId(UUID customerId) {
        return jpaRepository.countOpenByCustomerId(customerId);
    }

    @Override
    public int markOverdue(LocalDate today) {
        return jpaRepository.markOverdue(today);
    }
}
