package com.qespe.customer_service.core.loyalty.usecase;

import com.qespe.customer_service.core.customer.domain.Customer;
import com.qespe.customer_service.core.customer.port.out.CustomerRepositoryPort;
import com.qespe.customer_service.core.loyalty.domain.*;
import com.qespe.customer_service.core.loyalty.dto.*;
import com.qespe.customer_service.core.loyalty.port.in.LoyaltyUseCase;
import com.qespe.customer_service.core.loyalty.port.out.LoyaltyRepositoryPort;
import com.qespe.customer_service.shared.exception.BadRequestException;
import com.qespe.customer_service.shared.exception.BusinessException;
import com.qespe.customer_service.shared.exception.NotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoyaltyService implements LoyaltyUseCase {

    private static final Logger log = LoggerFactory.getLogger(LoyaltyService.class);

    private final LoyaltyRepositoryPort loyaltyRepo;
    private final CustomerRepositoryPort customerRepo;

    public LoyaltyService(LoyaltyRepositoryPort loyaltyRepo, CustomerRepositoryPort customerRepo) {
        this.loyaltyRepo = loyaltyRepo;
        this.customerRepo = customerRepo;
    }

    @Override
    @Transactional
    public LoyaltyProgram createProgram(CreateProgramRequest request, UUID actorId) {
        // One program per company
        loyaltyRepo.findProgramByCompanyId(request.companyId()).ifPresent(existing -> {
            throw new BusinessException("A loyalty program already exists for this company");
        });

        LoyaltyProgram program = new LoyaltyProgram(
                UUID.randomUUID(),
                request.companyId(),
                request.name(),
                request.pointsPerCurrency(),
                request.redemptionRate(),
                request.minPointsRedeem(),
                true,
                LocalDateTime.now(),
                actorId
        );
        LoyaltyProgram saved = loyaltyRepo.saveProgram(program);
        log.info("Created loyalty program id={} company={}", saved.id(), request.companyId());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public LoyaltyProgram getProgram(UUID companyId) {
        return loyaltyRepo.findProgramByCompanyId(companyId)
                .orElseThrow(() -> new NotFoundException("No loyalty program found for company: " + companyId));
    }

    @Override
    @Transactional
    public LoyaltyProgram updateProgram(UUID programId, UpdateProgramRequest request) {
        LoyaltyProgram existing = loyaltyRepo.findProgramById(programId)
                .orElseThrow(() -> new NotFoundException("Loyalty program not found: " + programId));

        LoyaltyProgram updated = new LoyaltyProgram(
                existing.id(),
                existing.companyId(),
                request.name(),
                request.pointsPerCurrency(),
                request.redemptionRate(),
                request.minPointsRedeem(),
                request.active(),
                existing.createdAt(),
                existing.createdBy()
        );
        return loyaltyRepo.saveProgram(updated);
    }

    @Override
    @Transactional
    public LoyaltyTier addTier(UUID programId, TierRequest request) {
        loyaltyRepo.findProgramById(programId)
                .orElseThrow(() -> new NotFoundException("Program not found: " + programId));

        LoyaltyTier tier = new LoyaltyTier(
                UUID.randomUUID(),
                programId,
                request.name(),
                request.minPoints(),
                request.earnMultiplier(),
                request.discountPercent() != null ? request.discountPercent() : BigDecimal.ZERO,
                request.sortOrder()
        );
        LoyaltyTier saved = loyaltyRepo.saveTier(tier);
        log.info("Added tier id={} name={} to program={}", saved.id(), saved.name(), programId);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoyaltyTier> getTiers(UUID programId) {
        return loyaltyRepo.findTiersByProgramId(programId);
    }

    @Override
    @Transactional
    public void deleteTier(UUID tierId) {
        loyaltyRepo.findTierById(tierId)
                .orElseThrow(() -> new NotFoundException("Tier not found: " + tierId));
        loyaltyRepo.deleteTier(tierId);
    }

    @Override
    @Transactional
    public LoyaltyAccount enrollCustomer(EnrollRequest request) {
        loyaltyRepo.findProgramById(request.programId())
                .orElseThrow(() -> new NotFoundException("Program not found: " + request.programId()));

        Optional<LoyaltyAccount> existing = loyaltyRepo.findAccountByCustomerAndProgram(
                request.customerId(), request.programId());
        if (existing.isPresent()) {
            return existing.get(); // Already enrolled — idempotent
        }

        // Find lowest tier (sort_order 0)
        List<LoyaltyTier> tiers = loyaltyRepo.findTiersByProgramId(request.programId());
        UUID initialTierId = tiers.stream()
                .min(Comparator.comparingInt(LoyaltyTier::sortOrder))
                .map(LoyaltyTier::id)
                .orElse(null);

        LoyaltyAccount account = new LoyaltyAccount(
                UUID.randomUUID(),
                request.customerId(),
                request.programId(),
                0,
                0,
                initialTierId,
                LocalDateTime.now()
        );
        LoyaltyAccount saved = loyaltyRepo.saveAccount(account);
        log.info("Enrolled customer={} in program={}", request.customerId(), request.programId());
        return saved;
    }

    @Override
    @Transactional
    public EarnResponse earnPoints(EarnPointsRequest request, UUID actorId) {
        // Find the account for this customer (any program)
        LoyaltyAccount account = loyaltyRepo.findAccountByCustomerId(request.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not enrolled in any loyalty program"));

        LoyaltyProgram program = loyaltyRepo.findProgramById(account.programId())
                .orElseThrow(() -> new NotFoundException("Loyalty program not found"));

        if (!program.active()) {
            throw new BusinessException("Loyalty program is not active");
        }

        // Calculate base points: saleTotal * pointsPerCurrency
        BigDecimal basePoints = request.saleTotal().multiply(program.pointsPerCurrency());

        // Apply tier multiplier
        BigDecimal multiplier = BigDecimal.ONE;
        if (account.currentTierId() != null) {
            multiplier = loyaltyRepo.findTierById(account.currentTierId())
                    .map(LoyaltyTier::earnMultiplier)
                    .orElse(BigDecimal.ONE);
        }

        int pointsEarned = basePoints.multiply(multiplier).setScale(0, RoundingMode.FLOOR).intValue();
        if (pointsEarned <= 0) {
            return new EarnResponse(0, account.currentPoints(), getTierName(account.currentTierId()), false);
        }

        int newBalance = account.currentPoints() + pointsEarned;
        int newLifetime = account.lifetimePoints() + pointsEarned;

        // Check tier upgrade
        List<LoyaltyTier> tiers = loyaltyRepo.findTiersByProgramId(account.programId());
        tiers.sort(Comparator.comparingInt(LoyaltyTier::minPoints).reversed());

        UUID newTierId = account.currentTierId();
        boolean tierUpgraded = false;
        for (LoyaltyTier tier : tiers) {
            if (newLifetime >= tier.minPoints()) {
                if (!tier.id().equals(account.currentTierId())) {
                    newTierId = tier.id();
                    tierUpgraded = true;
                }
                break;
            }
        }

        // Update account
        LoyaltyAccount updated = new LoyaltyAccount(
                account.id(),
                account.customerId(),
                account.programId(),
                newBalance,
                newLifetime,
                newTierId,
                account.enrolledAt()
        );
        loyaltyRepo.saveAccount(updated);

        // Record transaction
        LoyaltyTransaction tx = new LoyaltyTransaction(
                UUID.randomUUID(),
                account.id(),
                TransactionType.EARN,
                pointsEarned,
                newBalance,
                request.ticketId(),
                "SALE",
                "Points earned from sale",
                LocalDateTime.now(),
                actorId
        );
        loyaltyRepo.saveTransaction(tx);

        log.info("Earned {} points for customer={}, newBalance={}, tierUpgraded={}",
                pointsEarned, request.customerId(), newBalance, tierUpgraded);

        return new EarnResponse(pointsEarned, newBalance, getTierName(newTierId), tierUpgraded);
    }

    @Override
    @Transactional
    public RedeemResponse redeemPoints(RedeemPointsRequest request, UUID actorId) {
        LoyaltyAccount account = loyaltyRepo.findAccountByCustomerId(request.customerId())
                .orElseThrow(() -> new NotFoundException("Customer not enrolled in any loyalty program"));

        LoyaltyProgram program = loyaltyRepo.findProgramById(account.programId())
                .orElseThrow(() -> new NotFoundException("Loyalty program not found"));

        if (!program.active()) {
            throw new BusinessException("Loyalty program is not active");
        }

        if (request.points() < program.minPointsRedeem()) {
            throw new BadRequestException("Minimum points to redeem: " + program.minPointsRedeem());
        }

        if (request.points() > account.currentPoints()) {
            throw new BadRequestException("Insufficient points. Available: " + account.currentPoints());
        }

        int newBalance = account.currentPoints() - request.points();
        BigDecimal currencyValue = program.redemptionRate()
                .multiply(BigDecimal.valueOf(request.points()))
                .setScale(2, RoundingMode.HALF_UP);

        // Update account
        LoyaltyAccount updated = new LoyaltyAccount(
                account.id(),
                account.customerId(),
                account.programId(),
                newBalance,
                account.lifetimePoints(),
                account.currentTierId(),
                account.enrolledAt()
        );
        loyaltyRepo.saveAccount(updated);

        // Record transaction
        LoyaltyTransaction tx = new LoyaltyTransaction(
                UUID.randomUUID(),
                account.id(),
                TransactionType.REDEEM,
                -request.points(),
                newBalance,
                null,
                "REDEMPTION",
                "Points redeemed for discount",
                LocalDateTime.now(),
                actorId
        );
        loyaltyRepo.saveTransaction(tx);

        log.info("Redeemed {} points for customer={}, currencyValue={}, newBalance={}",
                request.points(), request.customerId(), currencyValue, newBalance);

        return new RedeemResponse(request.points(), currencyValue, newBalance);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(UUID customerId) {
        LoyaltyAccount account = loyaltyRepo.findAccountByCustomerId(customerId)
                .orElse(null);

        if (account == null) {
            return null; // Not enrolled — return null, frontend handles it
        }

        String customerName = customerRepo.findById(customerId)
                .map(Customer::legalName)
                .orElse("Unknown");

        return new AccountResponse(
                account.id(),
                account.customerId(),
                customerName,
                account.programId(),
                account.currentPoints(),
                account.lifetimePoints(),
                getTierName(account.currentTierId()),
                account.enrolledAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoyaltyTransaction> getTransactions(UUID customerId, Pageable pageable) {
        LoyaltyAccount account = loyaltyRepo.findAccountByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not enrolled in any loyalty program"));

        return loyaltyRepo.findTransactionsByAccountId(account.id(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AccountResponse> getMembers(UUID companyId, String search, Pageable pageable) {
        LoyaltyProgram program = loyaltyRepo.findProgramByCompanyId(companyId)
                .orElseThrow(() -> new NotFoundException("No loyalty program found for company: " + companyId));

        Page<LoyaltyAccount> accounts = loyaltyRepo.findAccountsByProgramId(program.id(), search, pageable);

        // Batch-load customer names
        List<UUID> customerIds = accounts.getContent().stream()
                .map(LoyaltyAccount::customerId)
                .distinct()
                .toList();

        Map<UUID, String> customerNames = new HashMap<>();
        for (UUID cid : customerIds) {
            customerRepo.findById(cid).ifPresent(c -> customerNames.put(cid, c.legalName()));
        }

        return accounts.map(a -> new AccountResponse(
                a.id(),
                a.customerId(),
                customerNames.getOrDefault(a.customerId(), "Unknown"),
                a.programId(),
                a.currentPoints(),
                a.lifetimePoints(),
                getTierName(a.currentTierId()),
                a.enrolledAt()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public LoyaltyDashboardResponse getDashboard(UUID companyId) {
        LoyaltyProgram program = loyaltyRepo.findProgramByCompanyId(companyId)
                .orElseThrow(() -> new NotFoundException("No loyalty program found for company: " + companyId));

        int totalMembers = loyaltyRepo.countAccountsByProgramId(program.id());
        long totalPoints = loyaltyRepo.sumCurrentPointsByProgramId(program.id());
        BigDecimal liability = program.redemptionRate().multiply(BigDecimal.valueOf(totalPoints))
                .setScale(2, RoundingMode.HALF_UP);

        long totalTx = loyaltyRepo.countTransactionsByProgramId(program.id());
        long redeemTx = loyaltyRepo.countRedemptionsByProgramId(program.id());
        double redemptionRate = totalTx > 0 ? (double) redeemTx / totalTx * 100 : 0;

        double avgPoints = totalMembers > 0 ? (double) totalPoints / totalMembers : 0;

        // Tier breakdown
        List<LoyaltyTier> tiers = loyaltyRepo.findTiersByProgramId(program.id());
        List<LoyaltyDashboardResponse.TierBreakdown> tierBreakdown = tiers.stream()
                .map(tier -> {
                    int count = loyaltyRepo.countAccountsByTierId(tier.id());
                    double pct = totalMembers > 0 ? (double) count / totalMembers * 100 : 0;
                    return new LoyaltyDashboardResponse.TierBreakdown(tier.name(), count, pct);
                })
                .collect(Collectors.toList());

        // Add "No Tier" count
        int tieredCount = tierBreakdown.stream().mapToInt(LoyaltyDashboardResponse.TierBreakdown::memberCount).sum();
        int noTierCount = totalMembers - tieredCount;
        if (noTierCount > 0) {
            double pct = (double) noTierCount / totalMembers * 100;
            tierBreakdown.add(0, new LoyaltyDashboardResponse.TierBreakdown("Sin nivel", noTierCount, pct));
        }

        return new LoyaltyDashboardResponse(
                totalMembers,
                totalPoints,
                liability,
                redemptionRate,
                avgPoints,
                tierBreakdown
        );
    }

    private String getTierName(UUID tierId) {
        if (tierId == null) return null;
        return loyaltyRepo.findTierById(tierId)
                .map(LoyaltyTier::name)
                .orElse(null);
    }
}
