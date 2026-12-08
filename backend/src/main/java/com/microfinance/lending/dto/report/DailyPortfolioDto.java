package com.microfinance.lending.dto.report;

import java.math.BigDecimal;
import java.util.UUID;

public class DailyPortfolioDto {
    private UUID branchId;
    private String branchName;
    private BigDecimal totalAum;
    private BigDecimal disbursements;
    private BigDecimal collections;
    private BigDecimal parAmount;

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

    public BigDecimal getTotalAum() {
        return this.totalAum;
    }

    public void setTotalAum(BigDecimal totalAum) {
        this.totalAum = totalAum;
    }

    public BigDecimal getDisbursements() {
        return this.disbursements;
    }

    public void setDisbursements(BigDecimal disbursements) {
        this.disbursements = disbursements;
    }

    public BigDecimal getCollections() {
        return this.collections;
    }

    public void setCollections(BigDecimal collections) {
        this.collections = collections;
    }

    public BigDecimal getParAmount() {
        return this.parAmount;
    }

    public void setParAmount(BigDecimal parAmount) {
        this.parAmount = parAmount;
    }

}