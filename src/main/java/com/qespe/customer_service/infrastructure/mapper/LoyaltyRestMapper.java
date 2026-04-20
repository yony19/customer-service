package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.loyalty.domain.LoyaltyProgram;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTier;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTransaction;
import com.qespe.customer_service.core.loyalty.dto.ProgramResponse;
import com.qespe.customer_service.core.loyalty.dto.TierResponse;
import com.qespe.customer_service.core.loyalty.dto.TransactionResponse;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoyaltyRestMapper {

    TierResponse toTierResponse(LoyaltyTier domain);

    @Mapping(target = "tiers", source = "tiers")
    ProgramResponse toProgramResponse(LoyaltyProgram program, List<TierResponse> tiers);

    @Mapping(target = "type", expression = "java(domain.type().name())")
    TransactionResponse toTransactionResponse(LoyaltyTransaction domain);
}
