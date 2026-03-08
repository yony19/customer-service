package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.infrastructure.persistence.entity.DocumentTypeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentTypePersistenceMapper {
    @Mapping(source = "active", target = "isActive")
    DocumentType toDomain(DocumentTypeEntity entity);

    @Mapping(source = "isActive", target = "active")
    DocumentTypeEntity toEntity(DocumentType domain);
}
