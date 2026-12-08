package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public class InsuranceRenewalRequest {

    @NotNull(message = "New end date is required")
    private LocalDate newEndDate;

    @NotNull(message = "Renewal premium is required")
    @Positive(message = "Renewal premium must be positive")
    private BigDecimal renewalPremium;

    // Getters and Setters
    public LocalDate getNewEndDate() { return newEndDate; }
    public void setNewEndDate(LocalDate newEndDate) { this.newEndDate = newEndDate; }
    public BigDecimal getRenewalPremium() { return renewalPremium; }
    public void setRenewalPremium(BigDecimal renewalPremium) { this.renewalPremium = renewalPremium; }
}
