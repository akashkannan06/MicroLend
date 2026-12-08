package com.microfinance.lending.dto;

import com.microfinance.lending.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ShgSavingsPassbookResponse {
    private LocalDate transactionDate;
    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal runningBalance;
    private String recordedBy;

    public ShgSavingsPassbookResponse(LocalDate transactionDate, TransactionType transactionType, BigDecimal amount, BigDecimal runningBalance, String recordedBy) {
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
        this.amount = amount;
        this.runningBalance = runningBalance;
        this.recordedBy = recordedBy;
    }

    // Getters and Setters
    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public TransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getRunningBalance() { return runningBalance; }
    public void setRunningBalance(BigDecimal runningBalance) { this.runningBalance = runningBalance; }
    public String getRecordedBy() { return recordedBy; }
    public void setRecordedBy(String recordedBy) { this.recordedBy = recordedBy; }
}
