package com.microfinance.lending.dto;

import com.microfinance.lending.enums.BranchType;
import java.util.UUID;

public class BranchRequest {
    private String name;
    private String code;
    private UUID parentId;
    private BranchType branchType;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public UUID getParentId() { return parentId; }
    public void setParentId(UUID parentId) { this.parentId = parentId; }
    public BranchType getBranchType() { return branchType; }
    public void setBranchType(BranchType branchType) { this.branchType = branchType; }
}
