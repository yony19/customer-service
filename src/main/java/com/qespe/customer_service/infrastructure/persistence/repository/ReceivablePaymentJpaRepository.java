package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.ReceivablePaymentEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceivablePaymentJpaRepository extends JpaRepository<ReceivablePaymentEntity, UUID> {

    List<ReceivablePaymentEntity> findByReceivableIdOrderByPaymentDateAsc(UUID receivableId);

    List<ReceivablePaymentEntity> findByReceivableIdInOrderByPaymentDateAsc(List<UUID> receivableIds);
}
