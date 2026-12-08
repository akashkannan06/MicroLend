package com.microfinance.lending.dto.report;

import java.math.BigDecimal;
import java.util.UUID;

public class LoanOfficerProductivityDto {
    private UUID officerId;
    private String officerName;
    private int applicationsProcessed;
    private BigDecimal disbursedAmount;
    private BigDecimal collectionEfficiency;

    public UUID getOfficerId() {
        return this.officerId;
    }

    public void setOfficerId(UUID officerId) {
        this.officerId = officerId;
    }

    public String getOfficerName() {
        return this.officerName;
    }

    public void setOfficerName(String officerName) {
        this.officerName = officerName;
    }

    public int getApplicationsProcessed() {
        return this.applicationsProcessed;
    }

    public void setApplicationsProcessed(int applicationsProcessed) {
        this.applicationsProcessed = applicationsProcessed;
    }

    public BigDecimal getDisbursedAmount() {
        return this.disbursedAmount;
    }

    public void setDisbursedAmount(BigDecimal disbursedAmount) {
        this.disbursedAmount = disbursedAmount;
    }

    public BigDecimal getCollectionEfficiency() {
        return this.collectionEfficiency;
    }

    public void setCollectionEfficiency(BigDecimal collectionEfficiency) {
        this.collectionEfficiency = collectionEfficiency;
    }

}