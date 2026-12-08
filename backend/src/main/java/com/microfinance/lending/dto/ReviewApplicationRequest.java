package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ReviewApplicationRequest {

    public enum Decision {
        APPROVE,
        REJECT,
        SEND_BACK
    }

    @NotNull(message = "Decision is required")
    private Decision decision;

    @NotBlank(message = "Remarks are required")
    private String remarks;

    private String rejectionReasonCode;

    public Decision getDecision() { return decision; }
    public void setDecision(Decision decision) { this.decision = decision; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public String getRejectionReasonCode() { return rejectionReasonCode; }
    public void setRejectionReasonCode(String rejectionReasonCode) { this.rejectionReasonCode = rejectionReasonCode; }
}
