package com.microfinance.lending.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "incentive_slabs")
public class IncentiveSlab {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "slab_id", updatable = false, nullable = false)
    private UUID slabId;

    @Column(name = "min_achievement_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal minAchievementPercent;

    @Column(name = "max_achievement_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxAchievementPercent;

    @Column(name = "incentive_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal incentiveAmount;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public IncentiveSlab() {}

    public UUID getSlabId() { return slabId; }
    public void setSlabId(UUID slabId) { this.slabId = slabId; }

    public BigDecimal getMinAchievementPercent() { return minAchievementPercent; }
    public void setMinAchievementPercent(BigDecimal minAchievementPercent) { this.minAchievementPercent = minAchievementPercent; }

    public BigDecimal getMaxAchievementPercent() { return maxAchievementPercent; }
    public void setMaxAchievementPercent(BigDecimal maxAchievementPercent) { this.maxAchievementPercent = maxAchievementPercent; }

    public BigDecimal getIncentiveAmount() { return incentiveAmount; }
    public void setIncentiveAmount(BigDecimal incentiveAmount) { this.incentiveAmount = incentiveAmount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
