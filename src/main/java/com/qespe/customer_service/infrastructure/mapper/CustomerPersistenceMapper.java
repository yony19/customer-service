package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.infrastructure.persistence.entity.CustomerEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerPersistenceMapper {
    @Mapping(source = "generic", target = "isGeneric")
    @Mapping(source = "taxpayer", target = "isTaxpayer")
    Customer toDomain(CustomerEntity entity);

    @Mapping(source = "isGeneric", target = "generic")
    @Mapping(source = "isTaxpayer", target = "taxpayer")
    CustomerEntity toEntity(Customer domain);
}
