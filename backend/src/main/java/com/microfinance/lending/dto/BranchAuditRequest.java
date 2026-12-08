package com.microfinance.lending.dto;

import java.util.List;

public class BranchAuditRequest {
    private String remarks;
    private List<AuditChecklistItemRequest> checklistItems;

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<AuditChecklistItemRequest> getChecklistItems() { return checklistItems; }
    public void setChecklistItems(List<AuditChecklistItemRequest> checklistItems) { this.checklistItems = checklistItems; }
}
