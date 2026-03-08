package com.qespe.customer_service.infrastructure.rest;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import com.qespe.customer_service.core.customer.dto.CustomerListItemResponse;
import com.qespe.customer_service.core.customer.dto.CustomerQuickSearchResponse;
import com.qespe.customer_service.core.customer.dto.CustomerRequest;
import com.qespe.customer_service.core.customer.dto.CustomerResponse;
import com.qespe.customer_service.core.customer.port.in.CustomerUseCase;
import com.qespe.customer_service.core.security.annotation.RequirePermission;
import com.qespe.customer_service.infrastructure.mapper.CustomerRestMapper;
import com.qespe.customer_service.shared.dto.PageResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/customers")
public class CustomerController {
    private final CustomerUseCase customerUseCase;
    private final CustomerRestMapper mapper;

    public CustomerController(CustomerUseCase customerUseCase, CustomerRestMapper mapper) {
        this.customerUseCase = customerUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    //@RequirePermission("customer:view")
    public PageResponse<CustomerListItemResponse> list(
            @RequestParam UUID companyId,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) CustomerType customerType,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Boolean isGeneric,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<CustomerListItemResponse> page = customerUseCase
                .list(companyId, status, customerType, documentType, isGeneric, pageable)
                .map(mapper::toListItem);
        return PageResponse.from(page);
    }

    @GetMapping("/search")
    //@RequirePermission("customer:view")
    public PageResponse<CustomerListItemResponse> search(
            @RequestParam UUID companyId,
            @RequestParam String q,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) CustomerType customerType,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Boolean isGeneric,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<CustomerListItemResponse> page = customerUseCase
                .search(companyId, q, status, customerType, documentType, isGeneric, pageable)
                .map(mapper::toListItem);
        return PageResponse.from(page);
    }

    @GetMapping("/quick-search")
    //@RequirePermission("customer:view")
    public List<CustomerQuickSearchResponse> quickSearch(
            @RequestParam UUID companyId,
            @RequestParam String q
    ) {
        return customerUseCase.quickSearch(companyId, q)
                .stream()
                .map(mapper::toQuickSearch)
                .toList();
    }

    @GetMapping("/generic")
    //@RequirePermission("customer:view")
    public CustomerResponse getGeneric(@RequestParam UUID companyId) {
        return mapper.toResponse(customerUseCase.getGenericByCompanyId(companyId));
    }

    @GetMapping("/{id}")
    //@RequirePermission("customer:view")
    public CustomerResponse getById(@PathVariable UUID id) {
        return mapper.toResponse(customerUseCase.getById(id));
    }

    @PostMapping
    //@RequirePermission("customer:create")
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        Customer created = customerUseCase.create(mapper.toDomain(request));
        return mapper.toResponse(created);
    }

    @PutMapping("/{id}")
    //@RequirePermission("customer:update")
    public CustomerResponse update(@PathVariable UUID id, @Valid @RequestBody CustomerRequest request) {
        Customer updated = customerUseCase.update(id, mapper.toDomain(request));
        return mapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    //@RequirePermission("customer:delete")
    public void delete(@PathVariable UUID id, @RequestParam(required = false) UUID deletedBy) {
        customerUseCase.softDelete(id, deletedBy);
    }
}
