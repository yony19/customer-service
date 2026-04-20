package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.core.loyalty.domain.TransactionType;
import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyTransactionEntity;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoyaltyTransactionJpaRepository extends JpaRepository<LoyaltyTransactionEntity, UUID> {

    Page<LoyaltyTransactionEntity> findByAccountIdOrderByCreatedAtDesc(UUID accountId, Pageable pageable);

    @Query("SELECT COUNT(t) FROM LoyaltyTransactionEntity t WHERE t.type = :type AND t.accountId IN " +
            "(SELECT a.id FROM LoyaltyAccountEntity a WHERE a.programId = :programId)")
    long countByTypeAndProgramId(@Param("type") TransactionType type, @Param("programId") UUID programId);

    @Query("SELECT COUNT(t) FROM LoyaltyTransactionEntity t WHERE t.accountId IN " +
            "(SELECT a.id FROM LoyaltyAccountEntity a WHERE a.programId = :programId)")
    long countByProgramId(@Param("programId") UUID programId);
}
