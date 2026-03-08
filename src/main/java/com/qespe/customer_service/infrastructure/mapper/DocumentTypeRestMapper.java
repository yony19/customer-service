package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.core.documenttype.dto.DocumentTypeRequest;
import com.qespe.customer_service.core.documenttype.dto.DocumentTypeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentTypeRestMapper {
    @Mapping(target = "isActive", expression = "java(request.isActive() == null || request.isActive())")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    DocumentType toDomain(DocumentTypeRequest request);

    DocumentTypeResponse toResponse(DocumentType domain);
}
