package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.core.credit.port.out.ReceivablePaymentRepositoryPort;
import com.qespe.customer_service.infrastructure.mapper.ReceivablePaymentPersistenceMapper;
import com.qespe.customer_service.infrastructure.persistence.repository.ReceivablePaymentJpaRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ReceivablePaymentRepositoryAdapter implements ReceivablePaymentRepositoryPort {

    private final ReceivablePaymentJpaRepository jpaRepository;
    private final ReceivablePaymentPersistenceMapper mapper;

    public ReceivablePaymentRepositoryAdapter(
            ReceivablePaymentJpaRepository jpaRepository,
            ReceivablePaymentPersistenceMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ReceivablePayment save(ReceivablePayment payment) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(payment)));
    }

    @Override
    public List<ReceivablePayment> findByReceivableId(UUID receivableId) {
        return jpaRepository.findByReceivableIdOrderByPaymentDateAsc(receivableId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ReceivablePayment> findByReceivableIds(List<UUID> receivableIds) {
        return jpaRepository.findByReceivableIdInOrderByPaymentDateAsc(receivableIds)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
