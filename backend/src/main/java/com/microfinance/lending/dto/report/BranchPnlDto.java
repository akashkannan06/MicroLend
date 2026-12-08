package com.microfinance.lending.dto.report;

import java.math.BigDecimal;
import java.util.UUID;

public class BranchPnlDto {
    private UUID branchId;
    private String branchName;
    private BigDecimal interestIncome;
    private BigDecimal feesIncome;
    private BigDecimal operatingExpenses;
    private BigDecimal provisions;
    private BigDecimal netIncome;

    public UUID getBranchId() {
        return this.branchId;
    }

    public void setBranchId(UUID branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public BigDecimal getInterestIncome() {
        return this.interestIncome;
    }

    public void setInterestIncome(BigDecimal interestIncome) {
        this.interestIncome = interestIncome;
    }

    public BigDecimal getFeesIncome() {
        return this.feesIncome;
    }

    public void setFeesIncome(BigDecimal feesIncome) {
        this.feesIncome = feesIncome;
    }

    public BigDecimal getOperatingExpenses() {
        return this.operatingExpenses;
    }

    public void setOperatingExpenses(BigDecimal operatingExpenses) {
        this.operatingExpenses = operatingExpenses;
    }

    public BigDecimal getProvisions() {
        return this.provisions;
    }

    public void setProvisions(BigDecimal provisions) {
        this.provisions = provisions;
    }

    public BigDecimal getNetIncome() {
        return this.netIncome;
    }

    public void setNetIncome(BigDecimal netIncome) {
        this.netIncome = netIncome;
    }

}