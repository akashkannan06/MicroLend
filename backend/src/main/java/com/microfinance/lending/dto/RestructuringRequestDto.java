package com.microfinance.lending.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class RestructuringRequestDto {

    @NotNull(message = "Loan ID is required")
    private UUID loanId;

    @NotBlank(message = "Hardship reason is required")
    private String hardshipReason;

    @NotNull(message = "Revised tenure is required")
    @Min(value = 1, message = "Tenure must be at least 1 month")
    private Integer revisedTenureMonths;

    // Getters and Setters
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public String getHardshipReason() { return hardshipReason; }
    public void setHardshipReason(String hardshipReason) { this.hardshipReason = hardshipReason; }
    public Integer getRevisedTenureMonths() { return revisedTenureMonths; }
    public void setRevisedTenureMonths(Integer revisedTenureMonths) { this.revisedTenureMonths = revisedTenureMonths; }
}
