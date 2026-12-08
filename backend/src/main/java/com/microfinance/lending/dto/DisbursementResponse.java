package com.microfinance.lending.dto;

import com.microfinance.lending.enums.DisbursementMode;
import com.microfinance.lending.enums.DisbursementStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class DisbursementResponse {
    private UUID disbursementId;
    private UUID loanId;
    private BigDecimal amount;
    private DisbursementMode mode;
    private DisbursementStatus status;
    private String referenceNumber;
    private String bankResponse;
    private UUID initiatedBy;
    private UUID approvedBy;
    private UUID batchId;
    private LocalDateTime disbursedAt;
    
    public DisbursementResponse() {}

    public UUID getDisbursementId() { return disbursementId; }
    public void setDisbursementId(UUID disbursementId) { this.disbursementId = disbursementId; }
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public DisbursementMode getMode() { return mode; }
    public void setMode(DisbursementMode mode) { this.mode = mode; }
    public DisbursementStatus getStatus() { return status; }
    public void setStatus(DisbursementStatus status) { this.status = status; }
    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }
    public String getBankResponse() { return bankResponse; }
    public void setBankResponse(String bankResponse) { this.bankResponse = bankResponse; }
    public UUID getInitiatedBy() { return initiatedBy; }
    public void setInitiatedBy(UUID initiatedBy) { this.initiatedBy = initiatedBy; }
    public UUID getApprovedBy() { return approvedBy; }
    public void setApprovedBy(UUID approvedBy) { this.approvedBy = approvedBy; }
    public UUID getBatchId() { return batchId; }
    public void setBatchId(UUID batchId) { this.batchId = batchId; }
    public LocalDateTime getDisbursedAt() { return disbursedAt; }
    public void setDisbursedAt(LocalDateTime disbursedAt) { this.disbursedAt = disbursedAt; }
}
