package com.qespe.customer_service.infrastructure.rest;

import com.qespe.customer_service.core.loyalty.domain.LoyaltyProgram;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTier;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTransaction;
import com.qespe.customer_service.core.loyalty.dto.*;
import com.qespe.customer_service.core.loyalty.port.in.LoyaltyUseCase;
import com.qespe.customer_service.infrastructure.mapper.LoyaltyRestMapper;
import com.qespe.customer_service.infrastructure.security.util.SecurityUtils;
import com.qespe.customer_service.shared.dto.PageResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers/loyalty")
public class LoyaltyController {

    private final LoyaltyUseCase useCase;
    private final LoyaltyRestMapper mapper;
    private final SecurityUtils securityUtils;

    public LoyaltyController(LoyaltyUseCase useCase, LoyaltyRestMapper mapper, SecurityUtils securityUtils) {
        this.useCase = useCase;
        this.mapper = mapper;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/programs")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgramResponse createProgram(@Valid @RequestBody CreateProgramRequest request) {
        UUID actorId = securityUtils.getCurrentUserId();
        LoyaltyProgram program = useCase.createProgram(request, actorId);
        List<TierResponse> tiers = List.of();
        return mapper.toProgramResponse(program, tiers);
    }

    @GetMapping("/programs")
    public ProgramResponse getProgram(@RequestParam UUID companyId) {
        LoyaltyProgram program = useCase.getProgram(companyId);
        List<TierResponse> tiers = useCase.getTiers(program.id()).stream()
                .map(mapper::toTierResponse)
                .toList();
        return mapper.toProgramResponse(program, tiers);
    }

    @PutMapping("/programs/{id}")
    public ProgramResponse updateProgram(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProgramRequest request
    ) {
        LoyaltyProgram program = useCase.updateProgram(id, request);
        List<TierResponse> tiers = useCase.getTiers(program.id()).stream()
                .map(mapper::toTierResponse)
                .toList();
        return mapper.toProgramResponse(program, tiers);
    }

    @PostMapping("/programs/{programId}/tiers")
    @ResponseStatus(HttpStatus.CREATED)
    public TierResponse addTier(
            @PathVariable UUID programId,
            @Valid @RequestBody TierRequest request
    ) {
        LoyaltyTier tier = useCase.addTier(programId, request);
        return mapper.toTierResponse(tier);
    }

    @DeleteMapping("/tiers/{tierId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTier(@PathVariable UUID tierId) {
        useCase.deleteTier(tierId);
    }

    @PostMapping("/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse enrollCustomer(@Valid @RequestBody EnrollRequest request) {
        var account = useCase.enrollCustomer(request);
        return useCase.getAccount(account.customerId());
    }

    @PostMapping("/earn")
    public EarnResponse earnPoints(@Valid @RequestBody EarnPointsRequest request) {
        UUID actorId = securityUtils.getCurrentUserId();
        return useCase.earnPoints(request, actorId);
    }

    @PostMapping("/redeem")
    public RedeemResponse redeemPoints(@Valid @RequestBody RedeemPointsRequest request) {
        UUID actorId = securityUtils.getCurrentUserId();
        return useCase.redeemPoints(request, actorId);
    }

    @GetMapping("/accounts/{customerId}")
    public AccountResponse getAccount(@PathVariable UUID customerId) {
        return useCase.getAccount(customerId);
    }

    @GetMapping("/accounts/{customerId}/transactions")
    public PageResponse<TransactionResponse> getTransactions(
            @PathVariable UUID customerId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<TransactionResponse> page = useCase.getTransactions(customerId, pageable)
                .map(mapper::toTransactionResponse);
        return PageResponse.from(page);
    }

    @GetMapping("/members")
    public PageResponse<AccountResponse> getMembers(
            @RequestParam UUID companyId,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<AccountResponse> page = useCase.getMembers(companyId, search, pageable);
        return PageResponse.from(page);
    }

    @GetMapping("/dashboard")
    public LoyaltyDashboardResponse getDashboard(@RequestParam UUID companyId) {
        return useCase.getDashboard(companyId);
    }
}
