package com.microfinance.lending.dto;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;

public class NachMandateRequest {
    private UUID loanId;
    private UUID bankAccountId;
    private BigDecimal maxAmount;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;

    public NachMandateRequest() {}

    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public UUID getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(UUID bankAccountId) { this.bankAccountId = bankAccountId; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
