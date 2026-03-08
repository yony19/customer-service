package com.qespe.customer_service.core.documenttype.port.out;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.core.documenttype.domain.EntityType;
import java.util.List;
import java.util.Optional;

public interface DocumentTypeRepositoryPort {
    List<DocumentType> findAll(String countryCode, EntityType entityType, Boolean active);

    Optional<DocumentType> findByCode(String code);

    boolean existsByCode(String code);

    DocumentType save(DocumentType documentType);
}
