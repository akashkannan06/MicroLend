package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class InsuranceSummaryReportResponse {
    private BigDecimal totalCoverage;
    private BigDecimal premiumCollected;
    private long pendingClaimsCount;
    private long settledClaimsCount;

    public InsuranceSummaryReportResponse(BigDecimal totalCoverage, BigDecimal premiumCollected, long pendingClaimsCount, long settledClaimsCount) {
        this.totalCoverage = totalCoverage;
        this.premiumCollected = premiumCollected;
        this.pendingClaimsCount = pendingClaimsCount;
        this.settledClaimsCount = settledClaimsCount;
    }

    // Getters
    public BigDecimal getTotalCoverage() { return totalCoverage; }
    public BigDecimal getPremiumCollected() { return premiumCollected; }
    public long getPendingClaimsCount() { return pendingClaimsCount; }
    public long getSettledClaimsCount() { return settledClaimsCount; }
}
