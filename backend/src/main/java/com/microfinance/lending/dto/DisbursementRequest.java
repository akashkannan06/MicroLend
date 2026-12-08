package com.microfinance.lending.dto;

import com.microfinance.lending.enums.DisbursementMode;

import java.math.BigDecimal;
import java.util.UUID;

public class DisbursementRequest {
    private UUID loanId;
    private BigDecimal amount;
    private DisbursementMode mode;
    private UUID initiatedBy;
    private UUID bankAccountId; // Required for NEFT, RTGS

    public DisbursementRequest() {}

    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public DisbursementMode getMode() { return mode; }
    public void setMode(DisbursementMode mode) { this.mode = mode; }
    public UUID getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(UUID initiatedBy) { this.initiatedBy = initiatedBy; }
    public UUID getBankAccountId() { return bankAccountId; }
    public void setBankAccountId(UUID bankAccountId) { this.bankAccountId = bankAccountId; }
}
