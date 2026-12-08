package com.microfinance.lending.dto;

import com.microfinance.lending.enums.IncentiveStatus;
import java.math.BigDecimal;
import java.util.UUID;

public class OfficerIncentiveResponse {
    private UUID incentiveId;
    private UUID officerId;
    private Integer targetMonth;
    private Integer targetYear;
    private BigDecimal calculatedIncentive;
    private IncentiveStatus status;

    public UUID getIncentiveId() { return incentiveId; }
    public void setIncentiveId(UUID incentiveId) { this.incentiveId = incentiveId; }
    public UUID getOfficerId() { return officerId; }
    public void setOfficerId(UUID officerId) { this.officerId = officerId; }
    public Integer getTargetMonth() { return targetMonth; }
    public void setTargetMonth(Integer targetMonth) { this.targetMonth = targetMonth; }
    public Integer getTargetYear() { return targetYear; }
    public void setTargetYear(Integer targetYear) { this.targetYear = targetYear; }
    public BigDecimal getCalculatedIncentive() { return calculatedIncentive; }
    public void setCalculatedIncentive(BigDecimal calculatedIncentive) { this.calculatedIncentive = calculatedIncentive; }
    public IncentiveStatus getStatus() { return status; }
    public void setStatus(IncentiveStatus status) { this.status = status; }
}
