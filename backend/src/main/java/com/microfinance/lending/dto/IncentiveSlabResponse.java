package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class IncentiveSlabResponse {
    private UUID slabId;
    private BigDecimal minAchievementPercent;
    private BigDecimal maxAchievementPercent;
    private BigDecimal incentiveAmount;

    public UUID getSlabId() { return slabId; }
    public void setSlabId(UUID slabId) { this.slabId = slabId; }
    public BigDecimal getMinAchievementPercent() { return minAchievementPercent; }
    public void setMinAchievementPercent(BigDecimal minAchievementPercent) { this.minAchievementPercent = minAchievementPercent; }
    public BigDecimal getMaxAchievementPercent() { return maxAchievementPercent; }
    public void setMaxAchievementPercent(BigDecimal maxAchievementPercent) { this.maxAchievementPercent = maxAchievementPercent; }
    public BigDecimal getIncentiveAmount() { return incentiveAmount; }
    public void setIncentiveAmount(BigDecimal incentiveAmount) { this.incentiveAmount = incentiveAmount; }
}
