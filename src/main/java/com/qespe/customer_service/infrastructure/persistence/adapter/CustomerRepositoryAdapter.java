package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import com.qespe.customer_service.core.customer.port.out.CustomerRepositoryPort;
import com.qespe.customer_service.infrastructure.mapper.CustomerPersistenceMapper;
import com.qespe.customer_service.infrastructure.persistence.entity.CustomerEntity;
import com.qespe.customer_service.infrastructure.persistence.repository.CustomerJpaRepository;
import com.qespe.customer_service.infrastructure.persistence.repository.CustomerQuickSearchView;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class CustomerRepositoryAdapter implements CustomerRepositoryPort {
    private final CustomerJpaRepository jpaRepository;
    private final CustomerPersistenceMapper mapper;

    public CustomerRepositoryAdapter(CustomerJpaRepository jpaRepository, CustomerPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Customer save(Customer customer) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(customer)));
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Page<Customer> list(
            UUID companyId,
            CustomerStatus status,
            CustomerType customerType,
            String documentType,
            Boolean isGeneric,
            Pageable pageable
    ) {
        Specification<CustomerEntity> spec = baseSpec(companyId, status, customerType, documentType, isGeneric);
        return jpaRepository.findAll(spec, pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Customer> search(
            UUID companyId,
            String q,
            CustomerStatus status,
            CustomerType customerType,
            String documentType,
            Boolean isGeneric,
            Pageable pageable
    ) {
        Specification<CustomerEntity> spec = baseSpec(companyId, status, customerType, documentType, isGeneric)
                .and((root, query, cb) -> {
                    String pattern = "%" + q.toLowerCase() + "%";
                    return cb.or(
                            cb.like(cb.lower(root.get("legalName").as(String.class)), pattern),
                            cb.like(cb.lower(root.get("tradeName").as(String.class)), pattern),
                            cb.like(cb.lower(root.get("documentNumber").as(String.class)), pattern),
                            cb.like(cb.lower(root.get("customerCode").as(String.class)), pattern)
                    );
                });
        return jpaRepository.findAll(spec, pageable).map(mapper::toDomain);
    }

    @Override
    public List<Customer> quickSearch(UUID companyId, String q, int limit) {
        List<CustomerQuickSearchView> rows = jpaRepository.quickSearch(companyId, q, limit);
        return rows.stream()
                .map(row -> new Customer(
                        row.getId(),
                        companyId,
                        row.getCustomerCode(),
                        null,
                        row.getDocumentType(),
                        row.getDocumentNumber(),
                        row.getLegalName(),
                        row.getTradeName(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        false,
                        false,
                        null,
                        null,
                        null,
                        null,
                        0,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ))
                .toList();
    }

    @Override
    public Optional<Customer> findGenericByCompanyId(UUID companyId) {
        return jpaRepository.findByCompanyIdAndIsGenericTrueAndDeletedAtIsNull(companyId).map(mapper::toDomain);
    }

    @Override
    public Integer findMaxGeneratedCustomerCodeSequence(UUID companyId) {
        return jpaRepository.findMaxGeneratedCustomerCodeSequence(companyId);
    }

    @Override
    public boolean existsByCompanyIdAndCustomerCode(UUID companyId, String customerCode) {
        return jpaRepository.existsByCompanyIdAndCustomerCodeAndDeletedAtIsNull(companyId, customerCode);
    }

    @Override
    public void updateCreditConfig(UUID customerId, BigDecimal creditLimit, int paymentTermsDays, String creditStatus, UUID approvedBy) {
        jpaRepository.updateCreditConfig(customerId, creditLimit, paymentTermsDays, creditStatus, approvedBy, LocalDateTime.now());
    }

    private Specification<CustomerEntity> baseSpec(
            UUID companyId,
            CustomerStatus status,
            CustomerType customerType,
            String documentType,
            Boolean isGeneric
    ) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();
            predicates = cb.and(predicates, cb.equal(root.get("companyId"), companyId));
            predicates = cb.and(predicates, cb.isNull(root.get("deletedAt")));
            if (status != null) {
                predicates = cb.and(predicates, cb.equal(root.get("status"), status));
            }
            if (customerType != null) {
                predicates = cb.and(predicates, cb.equal(root.get("customerType"), customerType));
            }
            if (documentType != null && !documentType.isBlank()) {
                predicates = cb.and(predicates, cb.equal(root.get("documentType"), documentType));
            }
            if (isGeneric != null) {
                predicates = cb.and(predicates, cb.equal(root.get("isGeneric"), isGeneric));
            }
            return predicates;
        };
    }
}
