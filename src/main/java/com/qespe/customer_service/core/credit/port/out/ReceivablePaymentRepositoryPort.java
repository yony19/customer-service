package com.qespe.customer_service.core.credit.port.out;

import com.qespe.customer_service.core.credit.domain.ReceivablePayment;
import java.util.List;
import java.util.UUID;

public interface ReceivablePaymentRepositoryPort {

    ReceivablePayment save(ReceivablePayment payment);

    List<ReceivablePayment> findByReceivableId(UUID receivableId);

    List<ReceivablePayment> findByReceivableIds(List<UUID> receivableIds);
}
