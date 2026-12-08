package com.microfinance.lending.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shg_profit_distributions")
public class ShgProfitDistribution {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "distribution_id", updatable = false, nullable = false)
    private UUID distributionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private JlgGroup group;

    @Column(name = "distribution_year", nullable = false)
    private Integer distributionYear;

    @Column(name = "total_profit", nullable = false)
    private BigDecimal totalProfit;

    @Column(name = "distributed_amount", nullable = false)
    private BigDecimal distributedAmount;

    @Column(name = "distributed_date", nullable = false)
    private LocalDate distributedDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public UUID getDistributionId() { return distributionId; }
    public void setDistributionId(UUID distributionId) { this.distributionId = distributionId; }
    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }
    public Integer getDistributionYear() { return distributionYear; }
    public void setDistributionYear(Integer distributionYear) { this.distributionYear = distributionYear; }
    public BigDecimal getTotalProfit() { return totalProfit; }
    public void setTotalProfit(BigDecimal totalProfit) { this.totalProfit = totalProfit; }
    public BigDecimal getDistributedAmount() { return distributedAmount; }
    public void setDistributedAmount(BigDecimal distributedAmount) { this.distributedAmount = distributedAmount; }
    public LocalDate getDistributedDate() { return distributedDate; }
    public void setDistributedDate(LocalDate distributedDate) { this.distributedDate = distributedDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
