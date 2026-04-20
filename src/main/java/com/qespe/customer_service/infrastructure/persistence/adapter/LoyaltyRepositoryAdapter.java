package com.qespe.customer_service.infrastructure.persistence.adapter;

import com.qespe.customer_service.core.loyalty.domain.*;
import com.qespe.customer_service.core.loyalty.port.out.LoyaltyRepositoryPort;
import com.qespe.customer_service.infrastructure.mapper.LoyaltyPersistenceMapper;
import com.qespe.customer_service.infrastructure.persistence.repository.LoyaltyAccountJpaRepository;
import com.qespe.customer_service.infrastructure.persistence.repository.LoyaltyProgramJpaRepository;
import com.qespe.customer_service.infrastructure.persistence.repository.LoyaltyTierJpaRepository;
import com.qespe.customer_service.infrastructure.persistence.repository.LoyaltyTransactionJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class LoyaltyRepositoryAdapter implements LoyaltyRepositoryPort {

    private final LoyaltyProgramJpaRepository programRepo;
    private final LoyaltyTierJpaRepository tierRepo;
    private final LoyaltyAccountJpaRepository accountRepo;
    private final LoyaltyTransactionJpaRepository txRepo;
    private final LoyaltyPersistenceMapper mapper;

    public LoyaltyRepositoryAdapter(
            LoyaltyProgramJpaRepository programRepo,
            LoyaltyTierJpaRepository tierRepo,
            LoyaltyAccountJpaRepository accountRepo,
            LoyaltyTransactionJpaRepository txRepo,
            LoyaltyPersistenceMapper mapper
    ) {
        this.programRepo = programRepo;
        this.tierRepo = tierRepo;
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
        this.mapper = mapper;
    }

    // Program

    @Override
    public LoyaltyProgram saveProgram(LoyaltyProgram program) {
        return mapper.toDomain(programRepo.save(mapper.toEntity(program)));
    }

    @Override
    public Optional<LoyaltyProgram> findProgramById(UUID id) {
        return programRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<LoyaltyProgram> findProgramByCompanyId(UUID companyId) {
        return programRepo.findByCompanyId(companyId).map(mapper::toDomain);
    }

    // Tier

    @Override
    public LoyaltyTier saveTier(LoyaltyTier tier) {
        return mapper.toDomain(tierRepo.save(mapper.toEntity(tier)));
    }

    @Override
    public List<LoyaltyTier> findTiersByProgramId(UUID programId) {
        return tierRepo.findByProgramIdOrderBySortOrderAsc(programId)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<LoyaltyTier> findTierById(UUID id) {
        return tierRepo.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteTier(UUID id) {
        tierRepo.deleteById(id);
    }

    // Account

    @Override
    public LoyaltyAccount saveAccount(LoyaltyAccount account) {
        return mapper.toDomain(accountRepo.save(mapper.toEntity(account)));
    }

    @Override
    public Optional<LoyaltyAccount> findAccountByCustomerAndProgram(UUID customerId, UUID programId) {
        return accountRepo.findByCustomerIdAndProgramId(customerId, programId).map(mapper::toDomain);
    }

    @Override
    public Optional<LoyaltyAccount> findAccountByCustomerId(UUID customerId) {
        return accountRepo.findByCustomerId(customerId).map(mapper::toDomain);
    }

    @Override
    public Page<LoyaltyAccount> findAccountsByProgramId(UUID programId, String customerSearch, Pageable pageable) {
        // For simplicity, search is not applied at DB level (would require join with customer table)
        // In production, consider a custom query with join
        return accountRepo.findByProgramId(programId, pageable).map(mapper::toDomain);
    }

    @Override
    public int countAccountsByProgramId(UUID programId) {
        return accountRepo.countByProgramId(programId);
    }

    @Override
    public long sumCurrentPointsByProgramId(UUID programId) {
        return accountRepo.sumCurrentPointsByProgramId(programId);
    }

    @Override
    public int countAccountsByTierId(UUID tierId) {
        return accountRepo.countByCurrentTierId(tierId);
    }

    // Transaction

    @Override
    public LoyaltyTransaction saveTransaction(LoyaltyTransaction transaction) {
        return mapper.toDomain(txRepo.save(mapper.toEntity(transaction)));
    }

    @Override
    public Page<LoyaltyTransaction> findTransactionsByAccountId(UUID accountId, Pageable pageable) {
        return txRepo.findByAccountIdOrderByCreatedAtDesc(accountId, pageable).map(mapper::toDomain);
    }

    @Override
    public long countRedemptionsByProgramId(UUID programId) {
        return txRepo.countByTypeAndProgramId(TransactionType.REDEEM, programId);
    }

    @Override
    public long countTransactionsByProgramId(UUID programId) {
        return txRepo.countByProgramId(programId);
    }
}
