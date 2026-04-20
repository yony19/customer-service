package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyAccountEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoyaltyAccountJpaRepository extends JpaRepository<LoyaltyAccountEntity, UUID> {

    Optional<LoyaltyAccountEntity> findByCustomerIdAndProgramId(UUID customerId, UUID programId);

    Optional<LoyaltyAccountEntity> findByCustomerId(UUID customerId);

    Page<LoyaltyAccountEntity> findByProgramId(UUID programId, Pageable pageable);

    int countByProgramId(UUID programId);

    @Query("SELECT COALESCE(SUM(a.currentPoints), 0) FROM LoyaltyAccountEntity a WHERE a.programId = :programId")
    long sumCurrentPointsByProgramId(@Param("programId") UUID programId);

    int countByCurrentTierId(UUID tierId);
}
