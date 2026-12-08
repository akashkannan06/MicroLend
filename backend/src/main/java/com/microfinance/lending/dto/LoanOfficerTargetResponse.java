package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class LoanOfficerTargetResponse {
    private UUID targetId;
    private UUID officerId;
    private Integer targetMonth;
    private Integer targetYear;
    private BigDecimal targetDisbursementAmount;
    private Integer targetLoanCount;
    private BigDecimal targetCollectionEfficiency;

    public UUID getTargetId() { return targetId; }
    public void setTargetId(UUID targetId) { this.targetId = targetId; }
    public UUID getOfficerId() { return officerId; }
    public void setOfficerId(UUID officerId) { this.officerId = officerId; }
    public Integer getTargetMonth() { return targetMonth; }
    public void setTargetMonth(Integer targetMonth) { this.targetMonth = targetMonth; }
    public Integer getTargetYear() { return targetYear; }
    public void setTargetYear(Integer targetYear) { this.targetYear = targetYear; }
    public BigDecimal getTargetDisbursementAmount() { return targetDisbursementAmount; }
    public void setTargetDisbursementAmount(BigDecimal targetDisbursementAmount) { this.targetDisbursementAmount = targetDisbursementAmount; }
    public Integer getTargetLoanCount() { return targetLoanCount; }
    public void setTargetLoanCount(Integer targetLoanCount) { this.targetLoanCount = targetLoanCount; }
    public BigDecimal getTargetCollectionEfficiency() { return targetCollectionEfficiency; }
    public void setTargetCollectionEfficiency(BigDecimal targetCollectionEfficiency) { this.targetCollectionEfficiency = targetCollectionEfficiency; }
}
