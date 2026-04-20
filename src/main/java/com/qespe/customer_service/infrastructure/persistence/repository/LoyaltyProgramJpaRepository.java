package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyProgramEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyProgramJpaRepository extends JpaRepository<LoyaltyProgramEntity, UUID> {

    Optional<LoyaltyProgramEntity> findByCompanyId(UUID companyId);
}
