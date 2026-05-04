package com.qespe.customer_service.infrastructure.rest;

import com.qespe.customer_service.core.documenttype.domain.EntityType;
import com.qespe.customer_service.core.documenttype.dto.DocumentTypeRequest;
import com.qespe.customer_service.core.documenttype.dto.DocumentTypeResponse;
import com.qespe.customer_service.core.documenttype.port.in.DocumentTypeUseCase;
import com.qespe.customer_service.core.security.annotation.RequirePermission;
import com.qespe.customer_service.infrastructure.mapper.DocumentTypeRestMapper;
import com.qespe.customer_service.shared.exception.BadRequestException;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/document-types")
public class DocumentTypeController {
    private final DocumentTypeUseCase documentTypeUseCase;
    private final DocumentTypeRestMapper mapper;

    public DocumentTypeController(DocumentTypeUseCase documentTypeUseCase, DocumentTypeRestMapper mapper) {
        this.documentTypeUseCase = documentTypeUseCase;
        this.mapper = mapper;
    }

    // No dedicated module exists; document types are catalog reference data
    // tied to customer management. Reads = anyone who can read customers.
    // Writes = admin (mapped to admin.system.modules:update).
    @GetMapping
    @RequirePermission("admin.customer.customer:read")
    public List<DocumentTypeResponse> list(
            @RequestParam(required = false) String countryCode,
            @RequestParam(required = false) EntityType entityType,
            @RequestParam(required = false) Boolean active
    ) {
        return documentTypeUseCase.list(countryCode, entityType, active)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/{code}")
    @RequirePermission("admin.customer.customer:read")
    public DocumentTypeResponse getByCode(@PathVariable String code) {
        return mapper.toResponse(documentTypeUseCase.getByCode(code));
    }

    @PostMapping
    @RequirePermission("admin.system.modules:update")
    public DocumentTypeResponse create(@Valid @RequestBody DocumentTypeRequest request) {
        return mapper.toResponse(documentTypeUseCase.create(mapper.toDomain(request)));
    }

    @PutMapping("/{code}")
    @RequirePermission("admin.system.modules:update")
    public DocumentTypeResponse update(
            @PathVariable String code,
            @Valid @RequestBody DocumentTypeRequest request
    ) {
        if (!code.equals(request.code())) {
            throw new BadRequestException("Path code and request code must match");
        }
        return mapper.toResponse(documentTypeUseCase.update(code, mapper.toDomain(request)));
    }
}
