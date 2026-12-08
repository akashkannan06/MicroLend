package com.microfinance.lending.dto.report;

import java.math.BigDecimal;

public class SubsidyTrackingDto {
    private String schemeName;
    private int loanCount;
    private BigDecimal totalAmount;

    public String getSchemeName() {
        return this.schemeName;
    }

    public void setSchemeName(String schemeName) {
        this.schemeName = schemeName;
    }

    public int getLoanCount() {
        return this.loanCount;
    }

    public void setLoanCount(int loanCount) {
        this.loanCount = loanCount;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

}