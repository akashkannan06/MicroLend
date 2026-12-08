package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class BranchAuditResponse {
    private UUID auditId;
    private UUID branchId;
    private UUID auditorId;
    private LocalDate auditDate;
    private BigDecimal complianceScore;
    private String remarks;
    private List<AuditChecklistItemResponse> checklistItems;

    public UUID getAuditId() { return auditId; }
    public void setAuditId(UUID auditId) { this.auditId = auditId; }
    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
    public UUID getAuditorId() { return auditorId; }
    public void setAuditorId(UUID auditorId) { this.auditorId = auditorId; }
    public LocalDate getAuditDate() { return auditDate; }
    public void setAuditDate(LocalDate auditDate) { this.auditDate = auditDate; }
    public BigDecimal getComplianceScore() { return complianceScore; }
    public void setComplianceScore(BigDecimal complianceScore) { this.complianceScore = complianceScore; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public List<AuditChecklistItemResponse> getChecklistItems() { return checklistItems; }
    public void setChecklistItems(List<AuditChecklistItemResponse> checklistItems) { this.checklistItems = checklistItems; }
}
