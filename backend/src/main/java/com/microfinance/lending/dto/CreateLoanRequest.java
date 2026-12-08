package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class CreateLoanRequest {

    @NotNull(message = "Application ID is required")
    private UUID applicationId;

    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }
}
