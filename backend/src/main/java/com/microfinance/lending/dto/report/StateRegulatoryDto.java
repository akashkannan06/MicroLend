package com.microfinance.lending.dto.report;

import java.math.BigDecimal;

public class StateRegulatoryDto {
    private String stateName;
    private int activeBorrowers;
    private BigDecimal totalPortfolio;
    private BigDecimal overduePortfolio;

    public String getStateName() {
        return this.stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public int getActiveBorrowers() {
        return this.activeBorrowers;
    }

    public void setActiveBorrowers(int activeBorrowers) {
        this.activeBorrowers = activeBorrowers;
    }

    public BigDecimal getTotalPortfolio() {
        return this.totalPortfolio;
    }

    public void setTotalPortfolio(BigDecimal totalPortfolio) {
        this.totalPortfolio = totalPortfolio;
    }

    public BigDecimal getOverduePortfolio() {
        return this.overduePortfolio;
    }

    public void setOverduePortfolio(BigDecimal overduePortfolio) {
        this.overduePortfolio = overduePortfolio;
    }

}