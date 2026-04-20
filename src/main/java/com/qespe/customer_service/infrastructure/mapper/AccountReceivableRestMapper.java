package com.qespe.customer_service.infrastructure.mapper;

import com.qespe.customer_service.core.credit.domain.AccountReceivable;
import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import com.qespe.customer_service.core.credit.dto.PaymentResponse;
import com.qespe.customer_service.core.credit.dto.ReceivableResponse;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface AccountReceivableRestMapper {

    @Mapping(target = "customerName", ignore = true)
    @Mapping(target = "daysOverdue", source = ".", qualifiedByName = "calcDaysOverdue")
    ReceivableResponse toResponse(AccountReceivable domain);

    PaymentResponse toPaymentResponse(ReceivablePayment domain);

    @Named("calcDaysOverdue")
    default int calcDaysOverdue(AccountReceivable ar) {
        if (ar.dueDate() == null) return 0;
        long days = ChronoUnit.DAYS.between(ar.dueDate(), LocalDate.now());
        return days > 0 ? (int) days : 0;
    }
}
