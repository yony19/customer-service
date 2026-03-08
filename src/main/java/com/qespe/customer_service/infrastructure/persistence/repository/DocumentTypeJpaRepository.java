package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.DocumentTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface DocumentTypeJpaRepository extends JpaRepository<DocumentTypeEntity, String>, JpaSpecificationExecutor<DocumentTypeEntity> {
}
