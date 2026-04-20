package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyTierEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoyaltyTierJpaRepository extends JpaRepository<LoyaltyTierEntity, UUID> {

    List<LoyaltyTierEntity> findByProgramIdOrderBySortOrderAsc(UUID programId);
}
