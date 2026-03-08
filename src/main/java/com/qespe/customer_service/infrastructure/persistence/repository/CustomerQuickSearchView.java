package com.qespe.customer_service.infrastructure.persistence.repository;

import java.util.UUID;

public interface CustomerQuickSearchView {
    UUID getId();

    String getCustomerCode();

    String getDocumentType();

    String getDocumentNumber();

    String getLegalName();

    String getTradeName();
}
