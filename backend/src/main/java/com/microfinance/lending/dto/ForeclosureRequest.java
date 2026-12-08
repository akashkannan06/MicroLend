package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class ForeclosureRequest {

    @NotBlank(message = "Transaction reference is required")
    private String transactionRef;

    private String paymentMode = "CASH";

    /** Optional: client can provide a known foreclosure amount; service will verify */
    private BigDecimal foreclosureAmount;

    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public BigDecimal getForeclosureAmount() { return foreclosureAmount; }
    public void setForeclosureAmount(BigDecimal foreclosureAmount) { this.foreclosureAmount = foreclosureAmount; }
}
