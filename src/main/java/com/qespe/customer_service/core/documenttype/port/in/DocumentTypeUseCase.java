package com.qespe.customer_service.core.documenttype.port.in;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.core.documenttype.domain.EntityType;
import java.util.List;

public interface DocumentTypeUseCase {
    List<DocumentType> list(String countryCode, EntityType entityType, Boolean active);

    DocumentType getByCode(String code);

    DocumentType create(DocumentType documentType);

    DocumentType update(String code, DocumentType documentType);
}
