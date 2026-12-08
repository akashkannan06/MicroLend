package com.microfinance.lending.dto.report;

import java.math.BigDecimal;

public class MfinDataDto {
    private String quarter;
    private int year;
    private int activeClients;
    private BigDecimal grossLoanPortfolio;
    private BigDecimal disbursementsDuringQuarter;

    public String getQuarter() {
        return this.quarter;
    }

    public void setQuarter(String quarter) {
        this.quarter = quarter;
    }

    public int getYear() {
        return this.year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getActiveClients() {
        return this.activeClients;
    }

    public void setActiveClients(int activeClients) {
        this.activeClients = activeClients;
    }

    public BigDecimal getGrossLoanPortfolio() {
        return this.grossLoanPortfolio;
    }

    public void setGrossLoanPortfolio(BigDecimal grossLoanPortfolio) {
        this.grossLoanPortfolio = grossLoanPortfolio;
    }

    public BigDecimal getDisbursementsDuringQuarter() {
        return this.disbursementsDuringQuarter;
    }

    public void setDisbursementsDuringQuarter(BigDecimal disbursementsDuringQuarter) {
        this.disbursementsDuringQuarter = disbursementsDuringQuarter;
    }

}