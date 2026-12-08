package com.microfinance.lending.dto;

import java.util.UUID;

public class VillageOrganisationRequest {
    private String voName;
    private UUID branchId;

    // Getters and Setters
    public String getVoName() { return voName; }
    public void setVoName(String voName) { this.voName = voName; }
    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
}
