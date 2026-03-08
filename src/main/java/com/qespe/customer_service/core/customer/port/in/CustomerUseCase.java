package com.qespe.customer_service.core.customer.port.in;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerUseCase {
    Customer create(Customer customer);

    Customer update(UUID id, Customer customer);

    Customer getById(UUID id);

    void softDelete(UUID id, UUID deletedBy);

    Page<Customer> list(UUID companyId, CustomerStatus status, CustomerType customerType, String documentType, Boolean isGeneric, Pageable pageable);

    Page<Customer> search(UUID companyId, String q, CustomerStatus status, CustomerType customerType, String documentType, Boolean isGeneric, Pageable pageable);

    List<Customer> quickSearch(UUID companyId, String q);

    Customer getGenericByCompanyId(UUID companyId);
}
