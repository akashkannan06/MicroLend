package com.microfinance.lending.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CashSubmissionRequest {

    @NotNull(message = "Reconciliation date is required")
    private LocalDate reconciliationDate;

    @NotNull(message = "Submitted cash amount is required")
    @DecimalMin(value = "0.00", message = "Amount must be zero or greater")
    private BigDecimal submittedCash;

    private String remarks;

    // Getters and Setters
    public LocalDate getReconciliationDate() { return reconciliationDate; }
    public void setReconciliationDate(LocalDate reconciliationDate) { this.reconciliationDate = reconciliationDate; }

    public BigDecimal getSubmittedCash() { return submittedCash; }
    public void setSubmittedCash(BigDecimal submittedCash) { this.submittedCash = submittedCash; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
