package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class ShgSavingsRequest {
    private UUID groupId;
    private UUID borrowerId;
    private BigDecimal amount;

    // Getters and Setters
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
