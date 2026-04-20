package com.qespe.customer_service.core.loyalty.port.in;

import com.qespe.customer_service.core.loyalty.domain.LoyaltyAccount;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyProgram;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTier;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTransaction;
import com.qespe.customer_service.core.loyalty.dto.*;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LoyaltyUseCase {

    LoyaltyProgram createProgram(CreateProgramRequest request, UUID actorId);

    LoyaltyProgram getProgram(UUID companyId);

    LoyaltyProgram updateProgram(UUID programId, UpdateProgramRequest request);

    LoyaltyTier addTier(UUID programId, TierRequest request);

    List<LoyaltyTier> getTiers(UUID programId);

    void deleteTier(UUID tierId);

    LoyaltyAccount enrollCustomer(EnrollRequest request);

    EarnResponse earnPoints(EarnPointsRequest request, UUID actorId);

    RedeemResponse redeemPoints(RedeemPointsRequest request, UUID actorId);

    AccountResponse getAccount(UUID customerId);

    Page<LoyaltyTransaction> getTransactions(UUID customerId, Pageable pageable);

    Page<AccountResponse> getMembers(UUID companyId, String search, Pageable pageable);

    LoyaltyDashboardResponse getDashboard(UUID companyId);
}
