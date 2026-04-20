package com.qespe.customer_service.core.customer.usecase;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import com.qespe.customer_service.core.customer.port.in.CustomerUseCase;
import com.qespe.customer_service.core.customer.port.out.CustomerRepositoryPort;
import com.qespe.customer_service.core.documenttype.port.out.DocumentTypeRepositoryPort;
import com.qespe.customer_service.shared.exception.BadRequestException;
import com.qespe.customer_service.shared.exception.ConflictException;
import com.qespe.customer_service.shared.exception.NotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService implements CustomerUseCase {
    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private static final String CODE_PREFIX = "CUS-";
    private static final int CODE_DIGITS = 6;

    private final CustomerRepositoryPort customerRepositoryPort;
    private final DocumentTypeRepositoryPort documentTypeRepositoryPort;

    public CustomerService(
            CustomerRepositoryPort customerRepositoryPort,
            DocumentTypeRepositoryPort documentTypeRepositoryPort
    ) {
        this.customerRepositoryPort = customerRepositoryPort;
        this.documentTypeRepositoryPort = documentTypeRepositoryPort;
    }

    @Override
    @Transactional
    public Customer create(Customer customer) {
        validate(customer);
        String resolvedCustomerCode = resolveCustomerCodeForCreate(customer.companyId(), customer.customerCode());
        LocalDateTime now = LocalDateTime.now();
        Customer toSave = new Customer(
                customer.id() == null ? UUID.randomUUID() : customer.id(),
                customer.companyId(),
                resolvedCustomerCode,
                customer.customerType(),
                customer.documentType(),
                customer.documentNumber(),
                customer.legalName(),
                customer.tradeName(),
                customer.email(),
                customer.phone(),
                customer.mobile(),
                customer.countryCode(),
                customer.state(),
                customer.city(),
                customer.district(),
                customer.addressLine1(),
                customer.addressLine2(),
                customer.postalCode(),
                customer.taxResponsibility(),
                customer.status() == null ? CustomerStatus.ACTIVE : customer.status(),
                customer.isGeneric(),
                customer.isTaxpayer(),
                customer.notes(),
                customer.creditLimit(),
                customer.creditBalance(),
                customer.creditStatus(),
                customer.paymentTermsDays(),
                customer.creditApprovedBy(),
                customer.creditApprovedAt(),
                now,
                null,
                null,
                customer.createdBy(),
                null,
                null
        );
        try {
            return customerRepositoryPort.save(toSave);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                    "A customer with the same document already exists for this company"
            );
        }
    }

    @Override
    @Transactional
    public Customer update(UUID id, Customer customer) {
        Customer current = getById(id);
        validate(customer);
        Customer toSave = new Customer(
                current.id(),
                customer.companyId(),
                current.customerCode(),
                customer.customerType(),
                customer.documentType(),
                customer.documentNumber(),
                customer.legalName(),
                customer.tradeName(),
                customer.email(),
                customer.phone(),
                customer.mobile(),
                customer.countryCode(),
                customer.state(),
                customer.city(),
                customer.district(),
                customer.addressLine1(),
                customer.addressLine2(),
                customer.postalCode(),
                customer.taxResponsibility(),
                customer.status() == null ? current.status() : customer.status(),
                customer.isGeneric(),
                customer.isTaxpayer(),
                customer.notes(),
                current.creditLimit(),
                current.creditBalance(),
                current.creditStatus(),
                current.paymentTermsDays(),
                current.creditApprovedBy(),
                current.creditApprovedAt(),
                current.createdAt(),
                LocalDateTime.now(),
                null,
                current.createdBy(),
                customer.updatedBy(),
                null
        );
        try {
            return customerRepositoryPort.save(toSave);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException(
                    "A customer with the same document already exists for this company"
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getById(UUID id) {
        return customerRepositoryPort.findById(id)
                .filter(customer -> customer.deletedAt() == null)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }

    @Override
    @Transactional
    public void softDelete(UUID id, UUID deletedBy) {
        Customer current = getById(id);
        Customer toSave = new Customer(
                current.id(),
                current.companyId(),
                current.customerCode(),
                current.customerType(),
                current.documentType(),
                current.documentNumber(),
                current.legalName(),
                current.tradeName(),
                current.email(),
                current.phone(),
                current.mobile(),
                current.countryCode(),
                current.state(),
                current.city(),
                current.district(),
                current.addressLine1(),
                current.addressLine2(),
                current.postalCode(),
                current.taxResponsibility(),
                current.status(),
                current.isGeneric(),
                current.isTaxpayer(),
                current.notes(),
                current.creditLimit(),
                current.creditBalance(),
                current.creditStatus(),
                current.paymentTermsDays(),
                current.creditApprovedBy(),
                current.creditApprovedAt(),
                current.createdAt(),
                current.updatedAt(),
                LocalDateTime.now(),
                current.createdBy(),
                current.updatedBy(),
                deletedBy
        );
        customerRepositoryPort.save(toSave);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Customer> list(
            UUID companyId,
            CustomerStatus status,
            CustomerType customerType,
            String documentType,
            Boolean isGeneric,
            Pageable pageable
    ) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }
        return customerRepositoryPort.list(companyId, status, customerType, documentType, isGeneric, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Customer> search(
            UUID companyId,
            String q,
            CustomerStatus status,
            CustomerType customerType,
            String documentType,
            Boolean isGeneric,
            Pageable pageable
    ) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }
        if (q == null || q.isBlank()) {
            throw new BadRequestException("q is required");
        }
        return customerRepositoryPort.search(companyId, q, status, customerType, documentType, isGeneric, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> quickSearch(UUID companyId, String q) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }
        if (q == null || q.isBlank()) {
            throw new BadRequestException("q is required");
        }
        return customerRepositoryPort.quickSearch(companyId, q, 20);
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getGenericByCompanyId(UUID companyId) {
        if (companyId == null) {
            throw new BadRequestException("companyId is required");
        }
        return customerRepositoryPort.findGenericByCompanyId(companyId)
                .orElseThrow(() -> new NotFoundException("Generic customer not found for company: " + companyId));
    }

    private void validate(Customer customer) {
        if (customer.legalName() == null || customer.legalName().isBlank()) {
            throw new BadRequestException("legalName is required");
        }
        if (customer.companyId() == null) {
            throw new BadRequestException("companyId is required");
        }
        if (customer.customerType() == null) {
            throw new BadRequestException("customerType is required");
        }
        if (customer.documentType() != null && customer.documentNumber() == null) {
            throw new BadRequestException("documentNumber is required when documentType is provided");
        }
        if (customer.isGeneric() && customer.customerType() != CustomerType.GENERIC) {
            throw new BadRequestException("customerType must be GENERIC when isGeneric is true");
        }
        if (customer.documentType() != null && !documentTypeRepositoryPort.existsByCode(customer.documentType())) {
            throw new BadRequestException("documentType does not exist: " + customer.documentType());
        }
    }

    private String resolveCustomerCodeForCreate(UUID companyId, String requestedCode) {
        if (requestedCode == null || requestedCode.isBlank()) {
            String generatedCode = generateCustomerCode(companyId);
            log.debug("Generated customerCode={} for companyId={}", generatedCode, companyId);
            return generatedCode;
        }
        return requestedCode.trim();
    }

    private String generateCustomerCode(UUID companyId) {
        int nextSequence = customerRepositoryPort.findMaxGeneratedCustomerCodeSequence(companyId) + 1;
        String candidateCode = formatCode(nextSequence);

        while (customerRepositoryPort.existsByCompanyIdAndCustomerCode(companyId, candidateCode)) {
            nextSequence++;
            candidateCode = formatCode(nextSequence);
        }
        return candidateCode;
    }

    private String formatCode(int sequence) {
        return CODE_PREFIX + String.format("%0" + CODE_DIGITS + "d", sequence);
    }
}
