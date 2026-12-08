package com.microfinance.lending.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PrepaymentRequest {

    @NotNull(message = "Prepayment amount is required")
    @DecimalMin(value = "0.01", message = "Prepayment amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "Transaction reference is required")
    private String transactionRef;

    private String paymentMode = "CASH";

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
}
