package com.qespe.customer_service.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loyalty_program")
public class LoyaltyProgramEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "points_per_currency", nullable = false, precision = 10, scale = 2)
    private BigDecimal pointsPerCurrency;

    @Column(name = "redemption_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal redemptionRate;

    @Column(name = "min_points_redeem", nullable = false)
    private int minPointsRedeem;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private UUID createdBy;

    // Getters and setters

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getCompanyId() { return companyId; }
    public void setCompanyId(UUID companyId) { this.companyId = companyId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPointsPerCurrency() { return pointsPerCurrency; }
    public void setPointsPerCurrency(BigDecimal pointsPerCurrency) { this.pointsPerCurrency = pointsPerCurrency; }

    public BigDecimal getRedemptionRate() { return redemptionRate; }
    public void setRedemptionRate(BigDecimal redemptionRate) { this.redemptionRate = redemptionRate; }

    public int getMinPointsRedeem() { return minPointsRedeem; }
    public void setMinPointsRedeem(int minPointsRedeem) { this.minPointsRedeem = minPointsRedeem; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public UUID getCreatedBy() { return createdBy; }
    public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }
}
