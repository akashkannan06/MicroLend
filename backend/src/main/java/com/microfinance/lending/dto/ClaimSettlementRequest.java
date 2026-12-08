package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ClaimSettlementRequest {

    @NotNull(message = "Settlement amount is required")
    @Positive(message = "Settlement amount must be positive")
    private BigDecimal settlementAmount;

    @NotNull(message = "Settlement date is required")
    private LocalDate settlementDate;

    // Getters and Setters
    public BigDecimal getSettlementAmount() { return settlementAmount; }
    public void setSettlementAmount(BigDecimal settlementAmount) { this.settlementAmount = settlementAmount; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public void setSettlementDate(LocalDate settlementDate) { this.settlementDate = settlementDate; }
}
