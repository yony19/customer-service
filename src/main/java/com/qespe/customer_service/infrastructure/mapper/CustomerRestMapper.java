package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.dto.CustomerListItemResponse;
import com.qespe.customer_service.core.customer.dto.CustomerQuickSearchResponse;
import com.qespe.customer_service.core.customer.dto.CustomerRequest;
import com.qespe.customer_service.core.customer.dto.CustomerResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerRestMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", expression = "java(defaultStatus(request.status()))")
    @Mapping(target = "isGeneric", expression = "java(request.isGeneric() != null && request.isGeneric())")
    @Mapping(target = "isTaxpayer", expression = "java(request.isTaxpayer() != null && request.isTaxpayer())")
    @Mapping(target = "creditLimit", ignore = true)
    @Mapping(target = "creditBalance", ignore = true)
    @Mapping(target = "creditStatus", ignore = true)
    @Mapping(target = "paymentTermsDays", ignore = true)
    @Mapping(target = "creditApprovedBy", ignore = true)
    @Mapping(target = "creditApprovedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdBy", source = "actorId")
    @Mapping(target = "updatedBy", source = "actorId")
    @Mapping(target = "deletedBy", ignore = true)
    Customer toDomain(CustomerRequest request);

    CustomerResponse toResponse(Customer domain);

    CustomerListItemResponse toListItem(Customer domain);

    CustomerQuickSearchResponse toQuickSearch(Customer domain);

    default CustomerStatus defaultStatus(CustomerStatus status) {
        return status == null ? CustomerStatus.ACTIVE : status;
    }
}
