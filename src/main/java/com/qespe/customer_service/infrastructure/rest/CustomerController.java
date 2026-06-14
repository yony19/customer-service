package com.qespe.customer_service.infrastructure.rest;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.domain.CustomerStatus;
import com.qespe.customer_service.core.customer.domain.CustomerType;
import com.qespe.customer_service.core.customer.dto.CustomerListItemResponse;
import com.qespe.customer_service.core.customer.dto.CustomerQuickSearchResponse;
import com.qespe.customer_service.core.customer.dto.CustomerRequest;
import com.qespe.customer_service.core.customer.dto.CustomerResponse;
import com.qespe.customer_service.core.customer.dto.DocumentLookupResponse;
import com.qespe.customer_service.core.customer.port.in.CustomerUseCase;
import com.qespe.customer_service.core.security.annotation.RequirePermission;
import com.qespe.customer_service.infrastructure.external.ApiPeruClient;
import com.qespe.customer_service.infrastructure.mapper.CustomerRestMapper;
import com.qespe.customer_service.infrastructure.security.util.SecurityUtils;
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
    private final SecurityUtils security;
    private final ApiPeruClient apiPeru;

    public CustomerController(CustomerUseCase customerUseCase, CustomerRestMapper mapper,
                             SecurityUtils security, ApiPeruClient apiPeru) {
        this.customerUseCase = customerUseCase;
        this.mapper = mapper;
        this.security = security;
        this.apiPeru = apiPeru;
    }

    /**
     * Consulta un documento (RUC/DNI) contra el proveedor externo para
     * autocompletar el alta de cliente. El frontend solo ingresa el numero.
     */
    @GetMapping("/lookup")
    @RequirePermission("admin.customer.customer:create")
    public DocumentLookupResponse lookup(
            @RequestParam String documentType,
            @RequestParam String number
    ) {
        String dt = documentType == null ? "" : documentType.trim().toUpperCase();
        String num = number == null ? "" : number.trim();
        return switch (dt) {
            case "RUC" -> apiPeru.lookupRuc(num);
            case "DNI" -> apiPeru.lookupDni(num);
            default -> throw new IllegalArgumentException(
                    "Tipo de documento no soportado para busqueda: " + documentType);
        };
    }

    /**
     * Multi-tenant guard: regular users can only operate on their own company.
     * Superadmins may pass any companyId (e.g. for support / debugging).
     */
    private UUID enforceCompany(UUID requested) {
        return security.isSuperadmin() ? requested : security.getCurrentCompanyId();
    }

    @GetMapping
    @RequirePermission("admin.customer.customer:read")
    public PageResponse<CustomerListItemResponse> list(
            @RequestParam UUID companyId,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) CustomerType customerType,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) Boolean isGeneric,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<CustomerListItemResponse> page = customerUseCase
                .list(enforceCompany(companyId), status, customerType, documentType, isGeneric, pageable)
                .map(mapper::toListItem);
        return PageResponse.from(page);
    }

    @GetMapping("/search")
    @RequirePermission("admin.customer.customer:read")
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
                .search(enforceCompany(companyId), q, status, customerType, documentType, isGeneric, pageable)
                .map(mapper::toListItem);
        return PageResponse.from(page);
    }

    @GetMapping("/quick-search")
    @RequirePermission("admin.customer.customer:read")
    public List<CustomerQuickSearchResponse> quickSearch(
            @RequestParam UUID companyId,
            @RequestParam String q
    ) {
        return customerUseCase.quickSearch(enforceCompany(companyId), q)
                .stream()
                .map(mapper::toQuickSearch)
                .toList();
    }

    @GetMapping("/generic")
    @RequirePermission("admin.customer.customer:read")
    public CustomerResponse getGeneric(@RequestParam UUID companyId) {
        return mapper.toResponse(customerUseCase.getGenericByCompanyId(enforceCompany(companyId)));
    }

    @GetMapping("/{id}")
    @RequirePermission("admin.customer.customer:read")
    public CustomerResponse getById(@PathVariable UUID id) {
        Customer c = customerUseCase.getById(id);
        // Multi-tenant guard: prevent cross-tenant lookup by raw UUID.
        if (!security.isSuperadmin() && !c.companyId().equals(security.getCurrentCompanyId())) {
            throw new java.util.NoSuchElementException("Cliente no encontrado.");
        }
        return mapper.toResponse(c);
    }

    @PostMapping
    @RequirePermission("admin.customer.customer:create")
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        Customer domain = mapper.toDomain(request);
        // Multi-tenant guard: ignore client-supplied companyId for non-superadmins.
        Customer scoped = withCompany(domain, enforceCompany(domain.companyId()));
        Customer created = customerUseCase.create(scoped);
        return mapper.toResponse(created);
    }

    @PutMapping("/{id}")
    @RequirePermission("admin.customer.customer:update")
    public CustomerResponse update(@PathVariable UUID id, @Valid @RequestBody CustomerRequest request) {
        // Verify the target row belongs to the caller's tenant before update.
        Customer existing = customerUseCase.getById(id);
        if (!security.isSuperadmin() && !existing.companyId().equals(security.getCurrentCompanyId())) {
            throw new java.util.NoSuchElementException("Cliente no encontrado.");
        }
        Customer domain = mapper.toDomain(request);
        Customer scoped = withCompany(domain, enforceCompany(domain.companyId()));
        Customer updated = customerUseCase.update(id, scoped);
        return mapper.toResponse(updated);
    }

    @DeleteMapping("/{id}")
    @RequirePermission("admin.customer.customer:delete")
    public void delete(@PathVariable UUID id, @RequestParam(required = false) UUID deletedBy) {
        // Same cross-tenant defense as update.
        Customer existing = customerUseCase.getById(id);
        if (!security.isSuperadmin() && !existing.companyId().equals(security.getCurrentCompanyId())) {
            throw new java.util.NoSuchElementException("Cliente no encontrado.");
        }
        customerUseCase.softDelete(id, deletedBy);
    }

    /** Returns a copy of the Customer record with companyId overridden. */
    private static Customer withCompany(Customer c, UUID companyId) {
        return new Customer(
                c.id(), companyId, c.customerCode(), c.customerType(), c.documentType(),
                c.documentNumber(), c.legalName(), c.tradeName(), c.email(), c.phone(),
                c.mobile(), c.countryCode(), c.state(), c.city(), c.district(),
                c.addressLine1(), c.addressLine2(), c.postalCode(), c.taxResponsibility(), c.status(),
                c.isGeneric(), c.isTaxpayer(), c.notes(), c.creditLimit(), c.creditBalance(),
                c.creditStatus(), c.paymentTermsDays(), c.creditApprovedBy(), c.creditApprovedAt(),
                c.createdAt(), c.updatedAt(), c.deletedAt(), c.createdBy(), c.updatedBy(), c.deletedBy()
        );
    }
}
