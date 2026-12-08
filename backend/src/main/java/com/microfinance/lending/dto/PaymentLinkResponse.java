package com.microfinance.lending.dto;

import com.microfinance.lending.enums.PaymentLinkStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import java.math.BigDecimal;

public class PaymentLinkResponse {
    private UUID linkId;
    private UUID loanId;
    private BigDecimal amount;
    private PaymentLinkStatus status;
    private String linkUrl;
    private String transactionReference;
    private LocalDateTime expiryDate;

    public PaymentLinkResponse() {}

    public UUID getLinkId() { return linkId; }
    public void setLinkId(UUID linkId) { this.linkId = linkId; }
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentLinkStatus getStatus() { return status; }
    public void setStatus(PaymentLinkStatus status) { this.status = status; }
    public String getLinkUrl() { return linkUrl; }
    public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public LocalDateTime getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDateTime expiryDate) { this.expiryDate = expiryDate; }
}
