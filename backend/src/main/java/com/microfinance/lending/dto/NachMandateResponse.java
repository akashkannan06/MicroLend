package com.microfinance.lending.dto;

import com.microfinance.lending.enums.MandateStatus;

import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;

public class NachMandateResponse {
    private UUID mandateId;
    private UUID loanId;
    private UUID bankAccountId;
    private String mandateReference;
    private MandateStatus status;
    private BigDecimal maxAmount;
    private String frequency;
    private LocalDate startDate;
    private LocalDate endDate;

    public NachMandateResponse() {}

    public UUID getMandateId() { return mandateId; }
    public void setMandateId(UUID mandateId) { this.mandateId = mandateId; }
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public UUID getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(UUID bankAccountId) { this.bankAccountId = bankAccountId; }
    public String getMandateReference() { return mandateReference; }
    public void setMandateReference(String mandateReference) { this.mandateReference = mandateReference; }
    public MandateStatus getStatus() { return status; }
    public void setStatus(MandateStatus status) { this.status = status; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
