package com.microfinance.lending.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class InterestWaiverRequest {

    @NotNull(message = "Waiver amount is required")
    @DecimalMin(value = "0.01", message = "Waiver amount must be greater than zero")
    private BigDecimal waiverAmount;

    @NotBlank(message = "Reason is required")
    private String reason;

    public BigDecimal getWaiverAmount() { return waiverAmount; }
    public void setWaiverAmount(BigDecimal waiverAmount) { this.waiverAmount = waiverAmount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
