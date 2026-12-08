package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class CreditAssessmentResponse {
    
    private Integer creditScore;
    private BigDecimal existingIndebtedness;
    private boolean eligible;
    private String remarks;

    public CreditAssessmentResponse() {}

    public CreditAssessmentResponse(Integer creditScore, BigDecimal existingIndebtedness, boolean eligible, String remarks) {
        this.creditScore = creditScore;
        this.existingIndebtedness = existingIndebtedness;
        this.eligible = eligible;
        this.remarks = remarks;
    }

    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
    public BigDecimal getExistingIndebtedness() { return existingIndebtedness; }
    public void setExistingIndebtedness(BigDecimal existingIndebtedness) { this.existingIndebtedness = existingIndebtedness; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
