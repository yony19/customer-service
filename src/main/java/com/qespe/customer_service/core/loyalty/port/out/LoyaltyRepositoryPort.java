package com.qespe.customer_service.core.loyalty.port.out;

import com.qespe.customer_service.core.loyalty.domain.LoyaltyAccount;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyProgram;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTier;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTransaction;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LoyaltyRepositoryPort {

    // Program
    LoyaltyProgram saveProgram(LoyaltyProgram program);
    Optional<LoyaltyProgram> findProgramById(UUID id);
    Optional<LoyaltyProgram> findProgramByCompanyId(UUID companyId);

    // Tier
    LoyaltyTier saveTier(LoyaltyTier tier);
    List<LoyaltyTier> findTiersByProgramId(UUID programId);
    Optional<LoyaltyTier> findTierById(UUID id);
    void deleteTier(UUID id);

    // Account
    LoyaltyAccount saveAccount(LoyaltyAccount account);
    Optional<LoyaltyAccount> findAccountByCustomerAndProgram(UUID customerId, UUID programId);
    Optional<LoyaltyAccount> findAccountByCustomerId(UUID customerId);
    Page<LoyaltyAccount> findAccountsByProgramId(UUID programId, String customerSearch, Pageable pageable);
    int countAccountsByProgramId(UUID programId);
    long sumCurrentPointsByProgramId(UUID programId);
    int countAccountsByTierId(UUID tierId);

    // Transaction
    LoyaltyTransaction saveTransaction(LoyaltyTransaction transaction);
    Page<LoyaltyTransaction> findTransactionsByAccountId(UUID accountId, Pageable pageable);
    long countRedemptionsByProgramId(UUID programId);
    long countTransactionsByProgramId(UUID programId);
}
