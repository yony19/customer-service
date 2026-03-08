package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.documenttype.domain.DocumentType;
import com.qespe.customer_service.core.documenttype.domain.EntityType;
import com.qespe.customer_service.core.documenttype.port.out.DocumentTypeRepositoryPort;
import com.qespe.customer_service.infrastructure.mapper.DocumentTypePersistenceMapper;
import com.qespe.customer_service.infrastructure.persistence.entity.DocumentTypeEntity;
import com.qespe.customer_service.infrastructure.persistence.repository.DocumentTypeJpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class DocumentTypeRepositoryAdapter implements DocumentTypeRepositoryPort {
    private final DocumentTypeJpaRepository jpaRepository;
    private final DocumentTypePersistenceMapper mapper;

    public DocumentTypeRepositoryAdapter(DocumentTypeJpaRepository jpaRepository, DocumentTypePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<DocumentType> findAll(String countryCode, EntityType entityType, Boolean active) {
        Specification<DocumentTypeEntity> spec = (root, query, cb) -> {
            var predicates = cb.conjunction();
            if (countryCode != null && !countryCode.isBlank()) {
                predicates = cb.and(predicates, cb.or(
                        cb.equal(root.get("countryCode"), countryCode),
                        cb.isNull(root.get("countryCode"))
                ));
            }
            if (entityType != null) {
                predicates = cb.and(predicates, root.get("entityType").in(entityType, EntityType.BOTH));
            }
            if (active != null) {
                predicates = cb.and(predicates, cb.equal(root.get("isActive"), active));
            }
            query.orderBy(cb.asc(root.get("name")));
            return predicates;
        };
        return jpaRepository.findAll(spec)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<DocumentType> findByCode(String code) {
        return jpaRepository.findById(code).map(mapper::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return jpaRepository.existsById(code);
    }

    @Override
    public DocumentType save(DocumentType documentType) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(documentType)));
    }
}
