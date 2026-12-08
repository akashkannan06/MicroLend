package com.microfinance.lending.dto;

import com.microfinance.lending.enums.BranchType;
import java.util.UUID;

public class BranchResponse {
    private UUID id;
    private String name;
    private String code;
    private UUID parentId;
    private BranchType branchType;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public UUID getParentId() { return parentId; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }
    public BranchType getBranchType() { return branchType; }
    public void setBranchType(BranchType branchType) { this.branchType = branchType; }
}
