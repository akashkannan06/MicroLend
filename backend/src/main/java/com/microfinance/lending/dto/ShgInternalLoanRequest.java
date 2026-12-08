package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class ShgInternalLoanRequest {
    private UUID groupId;
    private UUID borrowerId;
    private BigDecimal principal;
    private BigDecimal interestRate;
    private Integer tenureMonths;

    // Getters and Setters
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(BigDecimal principal) { this.principal = principal; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
}
