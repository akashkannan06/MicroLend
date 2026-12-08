package com.microfinance.lending.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class RecoveryActionPlanRequest {

    @NotNull(message = "Loan ID is required")
    private UUID loanId;

    @NotNull(message = "Assigned officer ID is required")
    private UUID assignedOfficerId;

    @NotNull(message = "Action plan date is required")
    private LocalDate actionPlanDate;

    @NotBlank(message = "Strategy is required")
    private String strategy;

    @NotNull(message = "Follow-up date is required")
    @Future(message = "Follow-up date must be in the future")
    private LocalDate followUpDate;

    private String remarks;

    // Getters and Setters
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public UUID getAssignedOfficerId() { return assignedOfficerId; }
    public void setAssignedOfficerId(UUID assignedOfficerId) { this.assignedOfficerId = assignedOfficerId; }
    public LocalDate getActionPlanDate() { return actionPlanDate; }
    public void setActionPlanDate(LocalDate actionPlanDate) { this.actionPlanDate = actionPlanDate; }
    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
