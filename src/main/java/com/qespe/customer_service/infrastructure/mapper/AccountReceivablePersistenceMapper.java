package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.infrastructure.persistence.entity.AccountReceivableEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AccountReceivablePersistenceMapper {

    AccountReceivable toDomain(AccountReceivableEntity entity);

    AccountReceivableEntity toEntity(AccountReceivable domain);
}
