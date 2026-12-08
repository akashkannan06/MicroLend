package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class StaffPerformanceDashboardDto {
    private BigDecimal activeAum;
    private Integer activeLoanCount;
    private BigDecimal currentMonthCollectionEfficiency;
    private BigDecimal currentMonthDisbursement;
    private Integer currentMonthLoanCount;
    private BigDecimal targetAchievementPercentage;
    private String recentPerformanceTrend;

    public BigDecimal getActiveAum() { return activeAum; }
    public void setActiveAum(BigDecimal activeAum) { this.activeAum = activeAum; }
    public Integer getActiveLoanCount() { return activeLoanCount; }
    public void setActiveLoanCount(Integer activeLoanCount) { this.activeLoanCount = activeLoanCount; }
    public BigDecimal getCurrentMonthCollectionEfficiency() { return currentMonthCollectionEfficiency; }
    public void setCurrentMonthCollectionEfficiency(BigDecimal currentMonthCollectionEfficiency) { this.currentMonthCollectionEfficiency = currentMonthCollectionEfficiency; }
    public BigDecimal getCurrentMonthDisbursement() { return currentMonthDisbursement; }
    public void setCurrentMonthDisbursement(BigDecimal currentMonthDisbursement) { this.currentMonthDisbursement = currentMonthDisbursement; }
    public Integer getCurrentMonthLoanCount() { return currentMonthLoanCount; }
    public void setCurrentMonthLoanCount(Integer currentMonthLoanCount) { this.currentMonthLoanCount = currentMonthLoanCount; }
    public BigDecimal getTargetAchievementPercentage() { return targetAchievementPercentage; }
    public void setTargetAchievementPercentage(BigDecimal targetAchievementPercentage) { this.targetAchievementPercentage = targetAchievementPercentage; }
    public String getRecentPerformanceTrend() { return recentPerformanceTrend; }
    public void setRecentPerformanceTrend(String recentPerformanceTrend) { this.recentPerformanceTrend = recentPerformanceTrend; }
}
