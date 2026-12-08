package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class AssignLeaderRequest {
    @NotNull(message = "New leader borrower ID is required")
    private UUID leaderBorrowerId;

    public UUID getLeaderBorrowerId() { return leaderBorrowerId; }
    public void setLeaderBorrowerId(UUID leaderBorrowerId) { this.leaderBorrowerId = leaderBorrowerId; }
}
