package com.microfinance.lending.dto;

import java.util.UUID;
import java.math.BigDecimal;

public class PaymentLinkRequest {
    private UUID loanId;
    private BigDecimal amount;
    
    public PaymentLinkRequest() {}
    
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
