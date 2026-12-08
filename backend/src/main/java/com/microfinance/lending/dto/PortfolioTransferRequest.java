package com.microfinance.lending.dto;

import java.util.UUID;

public class PortfolioTransferRequest {
    private UUID oldOfficerId;
    private UUID newOfficerId;
    private String reason;

    public UUID getOldOfficerId() { return oldOfficerId; }
    public void setOldOfficerId(UUID oldOfficerId) { this.oldOfficerId = oldOfficerId; }
    public UUID getNewOfficerId() { return newOfficerId; }
    public void setNewOfficerId(UUID newOfficerId) { this.newOfficerId = newOfficerId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
