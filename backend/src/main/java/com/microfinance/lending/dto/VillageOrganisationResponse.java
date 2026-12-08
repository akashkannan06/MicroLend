package com.microfinance.lending.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

public class VillageOrganisationResponse {
    private UUID voId;
    private String voName;
    private UUID branchId;
    private String branchName;
    private int shgCount;
    private LocalDateTime createdAt;
    
    // Additional basic details of linked SHGs could be added here if needed
    // private List<JlgGroupResponse> shgs;

    public UUID getVoId() { return voId; }
    public void setVoId(UUID voId) { this.voId = voId; }
    public String getVoName() { return voName; }
    public void setVoName(String voName) { this.voName = voName; }
    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
    public String getBranchName() { return branchName; }
    public void setBranchName(String branchName) { this.branchName = branchName; }
    public int getShgCount() { return shgCount; }
    public void setShgCount(int shgCount) { this.shgCount = shgCount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
