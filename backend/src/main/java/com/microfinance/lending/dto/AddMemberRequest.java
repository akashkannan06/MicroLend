package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class AddMemberRequest {
    @NotNull(message = "Borrower ID is required")
    private UUID borrowerId;

    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
}
