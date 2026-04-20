package com.qespe.customer_service.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "loyalty_tier")
public class LoyaltyTierEntity {

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "program_id", nullable = false)
    private UUID programId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "min_points", nullable = false)
    private int minPoints;

    @Column(name = "earn_multiplier", nullable = false, precision = 5, scale = 2)
    private BigDecimal earnMultiplier;

    @Column(name = "discount_percent", precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    // Getters and setters

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getProgramId() { return programId; }
    public void setProgramId(UUID programId) { this.programId = programId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getMinPoints() { return minPoints; }
    public void setMinPoints(int minPoints) { this.minPoints = minPoints; }

    public BigDecimal getEarnMultiplier() { return earnMultiplier; }
    public void setEarnMultiplier(BigDecimal earnMultiplier) { this.earnMultiplier = earnMultiplier; }

    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
