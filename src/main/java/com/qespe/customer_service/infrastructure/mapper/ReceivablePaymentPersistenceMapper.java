package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.infrastructure.persistence.entity.ReceivablePaymentEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReceivablePaymentPersistenceMapper {

    ReceivablePayment toDomain(ReceivablePaymentEntity entity);

    ReceivablePaymentEntity toEntity(ReceivablePayment domain);
}
