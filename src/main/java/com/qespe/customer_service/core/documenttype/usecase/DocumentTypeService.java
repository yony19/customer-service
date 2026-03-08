package com.qespe.customer_service.core.documenttype.usecase;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.core.documenttype.domain.EntityType;
import com.qespe.customer_service.core.documenttype.port.in.DocumentTypeUseCase;
import com.qespe.customer_service.core.documenttype.port.out.DocumentTypeRepositoryPort;
import com.qespe.customer_service.shared.exception.ConflictException;
import com.qespe.customer_service.shared.exception.NotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentTypeService implements DocumentTypeUseCase {
    private final DocumentTypeRepositoryPort repositoryPort;

    public DocumentTypeService(DocumentTypeRepositoryPort repositoryPort) {
        this.repositoryPort = repositoryPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentType> list(String countryCode, EntityType entityType, Boolean active) {
        Boolean activeFilter = active == null ? Boolean.TRUE : active;
        return repositoryPort.findAll(countryCode, entityType, activeFilter);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentType getByCode(String code) {
        return repositoryPort.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Document type not found: " + code));
    }

    @Override
    @Transactional
    public DocumentType create(DocumentType documentType) {
        if (repositoryPort.existsByCode(documentType.code())) {
            throw new ConflictException("Document type already exists with code: " + documentType.code());
        }
        DocumentType toSave = new DocumentType(
                documentType.code(),
                documentType.name(),
                documentType.countryCode(),
                documentType.entityType(),
                documentType.isActive(),
                LocalDateTime.now(),
                null
        );
        return repositoryPort.save(toSave);
    }

    @Override
    @Transactional
    public DocumentType update(String code, DocumentType documentType) {
        DocumentType current = getByCode(code);
        DocumentType toSave = new DocumentType(
                current.code(),
                documentType.name(),
                documentType.countryCode(),
                documentType.entityType(),
                documentType.isActive(),
                current.createdAt(),
                LocalDateTime.now()
        );
        return repositoryPort.save(toSave);
    }
}
