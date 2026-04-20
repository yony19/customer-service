package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.loyalty.domain.LoyaltyAccount;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyProgram;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTier;
import com.qespe.customer_service.core.loyalty.domain.LoyaltyTransaction;
import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyAccountEntity;
import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyProgramEntity;
import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyTierEntity;
import com.qespe.customer_service.infrastructure.persistence.entity.LoyaltyTransactionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoyaltyPersistenceMapper {

    LoyaltyProgram toDomain(LoyaltyProgramEntity entity);
    LoyaltyProgramEntity toEntity(LoyaltyProgram domain);

    LoyaltyTier toDomain(LoyaltyTierEntity entity);
    LoyaltyTierEntity toEntity(LoyaltyTier domain);

    LoyaltyAccount toDomain(LoyaltyAccountEntity entity);
    LoyaltyAccountEntity toEntity(LoyaltyAccount domain);

    LoyaltyTransaction toDomain(LoyaltyTransactionEntity entity);
    LoyaltyTransactionEntity toEntity(LoyaltyTransaction domain);
}
