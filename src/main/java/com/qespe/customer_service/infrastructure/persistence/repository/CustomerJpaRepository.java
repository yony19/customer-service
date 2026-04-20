package com.qespe.customer_service.infrastructure.persistence.repository;

import com.qespe.customer_service.infrastructure.persistence.entity.CustomerEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, UUID>, JpaSpecificationExecutor<CustomerEntity> {
    Optional<CustomerEntity> findByCompanyIdAndIsGenericTrueAndDeletedAtIsNull(UUID companyId);

    boolean existsByCompanyIdAndCustomerCodeAndDeletedAtIsNull(UUID companyId, String customerCode);

    @Query(
            value = """
                    SELECT COALESCE(MAX(CAST(SUBSTRING(c.customer_code, 5) AS INTEGER)), 0)
                    FROM customer c
                    WHERE c.company_id = :companyId
                      AND c.deleted_at IS NULL
                      AND c.customer_code ~ '^CUS-[0-9]{6}$'
                    """,
            nativeQuery = true
    )
    Integer findMaxGeneratedCustomerCodeSequence(@Param("companyId") UUID companyId);

    @Query(
            value = """
                    SELECT c.id AS id,
                           c.customer_code AS customerCode,
                           c.document_type AS documentType,
                           c.document_number AS documentNumber,
                           c.legal_name AS legalName,
                           c.trade_name AS tradeName
                    FROM customer c
                    WHERE c.deleted_at IS NULL
                      AND c.company_id = :companyId
                      AND (
                           LOWER(c.legal_name) LIKE LOWER(CONCAT('%', :q, '%'))
                           OR LOWER(COALESCE(c.trade_name, '')) LIKE LOWER(CONCAT('%', :q, '%'))
                           OR LOWER(COALESCE(c.document_number, '')) LIKE LOWER(CONCAT('%', :q, '%'))
                           OR LOWER(COALESCE(c.customer_code, '')) LIKE LOWER(CONCAT('%', :q, '%'))
                      )
                    ORDER BY
                        CASE
                            WHEN LOWER(c.customer_code) = LOWER(:q) THEN 1
                            WHEN LOWER(c.document_number) = LOWER(:q) THEN 2
                            WHEN LOWER(c.legal_name) LIKE LOWER(CONCAT(:q, '%')) THEN 3
                            WHEN LOWER(COALESCE(c.trade_name, '')) LIKE LOWER(CONCAT(:q, '%')) THEN 4
                            ELSE 5
                        END,
                        c.legal_name ASC
                    LIMIT :limit
                    """,
            nativeQuery = true
    )
    List<CustomerQuickSearchView> quickSearch(
            @Param("companyId") UUID companyId,
            @Param("q") String q,
            @Param("limit") int limit
    );

    @Modifying
    @Query(
            value = """
                    UPDATE customer SET
                        credit_limit = :creditLimit,
                        payment_terms_days = :paymentTermsDays,
                        credit_status = :creditStatus,
                        credit_approved_by = :approvedBy,
                        credit_approved_at = :approvedAt,
                        updated_at = :approvedAt
                    WHERE id = :customerId
                    """,
            nativeQuery = true
    )
    void updateCreditConfig(
            @Param("customerId") UUID customerId,
            @Param("creditLimit") BigDecimal creditLimit,
            @Param("paymentTermsDays") int paymentTermsDays,
            @Param("creditStatus") String creditStatus,
            @Param("approvedBy") UUID approvedBy,
            @Param("approvedAt") LocalDateTime approvedAt
    );
}
