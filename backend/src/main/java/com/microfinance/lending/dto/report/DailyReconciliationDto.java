package com.microfinance.lending.dto.report;

import java.math.BigDecimal;
import java.util.UUID;

public class DailyReconciliationDto {
    private UUID branchId;
    private BigDecimal totalDisbursementsInitiated = BigDecimal.ZERO;
    private BigDecimal totalDisbursementsSuccessful = BigDecimal.ZERO;
    private BigDecimal totalDisbursementsFailed = BigDecimal.ZERO;
    private BigDecimal totalDisbursementsReversed = BigDecimal.ZERO;

    private BigDecimal totalCashCollections = BigDecimal.ZERO;
    private BigDecimal totalDigitalCollections = BigDecimal.ZERO;
    
    private BigDecimal expectedCashAtBranch = BigDecimal.ZERO;
    private BigDecimal actualCashAtBranch = BigDecimal.ZERO; // From CashReconciliation if available
    private BigDecimal cashVariance = BigDecimal.ZERO;

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public BigDecimal getTotalDisbursementsInitiated() { return totalDisbursementsInitiated; }
    public void setTotalDisbursementsInitiated(BigDecimal val) { this.totalDisbursementsInitiated = val; }

    public BigDecimal getTotalDisbursementsSuccessful() { return totalDisbursementsSuccessful; }
    public void setTotalDisbursementsSuccessful(BigDecimal val) { this.totalDisbursementsSuccessful = val; }

    public BigDecimal getTotalDisbursementsFailed() { return totalDisbursementsFailed; }
    public void setTotalDisbursementsFailed(BigDecimal val) { this.totalDisbursementsFailed = val; }

    public BigDecimal getTotalDisbursementsReversed() { return totalDisbursementsReversed; }
    public void setTotalDisbursementsReversed(BigDecimal val) { this.totalDisbursementsReversed = val; }

    public BigDecimal getTotalCashCollections() { return totalCashCollections; }
    public void setTotalCashCollections(BigDecimal val) { this.totalCashCollections = val; }

    public BigDecimal getTotalDigitalCollections() { return totalDigitalCollections; }
    public void setTotalDigitalCollections(BigDecimal val) { this.totalDigitalCollections = val; }

    public BigDecimal getExpectedCashAtBranch() { return expectedCashAtBranch; }
    public void setExpectedCashAtBranch(BigDecimal val) { this.expectedCashAtBranch = val; }

    public BigDecimal getActualCashAtBranch() { return actualCashAtBranch; }
    public void setActualCashAtBranch(BigDecimal val) { this.actualCashAtBranch = val; }

    public BigDecimal getCashVariance() { return cashVariance; }
    public void setCashVariance(BigDecimal val) { this.cashVariance = val; }
}
