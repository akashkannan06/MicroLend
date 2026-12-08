package com.microfinance.lending.dto;

import com.microfinance.lending.enums.VisitPlanStatus;
import java.time.LocalDate;
import java.util.UUID;

public class VisitPlanResponse {
    private UUID planId;
    private UUID officerId;
    private UUID borrowerId;
    private UUID groupId;
    private LocalDate plannedDate;
    private String purpose;
    private VisitPlanStatus status;
    private String notes;

    public UUID getPlanId() { return planId; }
    public void setPlanId(UUID planId) { this.planId = planId; }
    public UUID getOfficerId() { return officerId; }
    public void setOfficerId(UUID officerId) { this.officerId = officerId; }
    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public LocalDate getPlannedDate() { return plannedDate; }
    public void setPlannedDate(LocalDate plannedDate) { this.plannedDate = plannedDate; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public VisitPlanStatus getStatus() { return status; }
    public void setStatus(VisitPlanStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
