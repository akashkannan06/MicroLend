package com.microfinance.lending.dto.report;

import java.math.BigDecimal;

public class RbiPrioritySectorDto {
    private String sector;
    private int loanCount;
    private BigDecimal totalAmount;

    public String getSector() {
        return this.sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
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