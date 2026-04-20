package com.qespe.customer_service.core.customer.port.out;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerRepositoryPort {
    Customer save(Customer customer);

    Optional<Customer> findById(UUID id);

    Page<Customer> list(UUID companyId, CustomerStatus status, CustomerType customerType, String documentType, Boolean isGeneric, Pageable pageable);

    Page<Customer> search(UUID companyId, String q, CustomerStatus status, CustomerType customerType, String documentType, Boolean isGeneric, Pageable pageable);

    List<Customer> quickSearch(UUID companyId, String q, int limit);

    Optional<Customer> findGenericByCompanyId(UUID companyId);

    Integer findMaxGeneratedCustomerCodeSequence(UUID companyId);

    boolean existsByCompanyIdAndCustomerCode(UUID companyId, String customerCode);

    void updateCreditConfig(UUID customerId, BigDecimal creditLimit, int paymentTermsDays, String creditStatus, UUID approvedBy);
}
