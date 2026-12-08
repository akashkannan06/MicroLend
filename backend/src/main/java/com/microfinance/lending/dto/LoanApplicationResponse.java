package com.microfinance.lending.dto;

import com.microfinance.lending.enums.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class LoanApplicationResponse {

    private UUID applicationId;
    private String applicationNumber;
    private UUID borrowerId;
    private String borrowerName;
    private UUID groupId;
    private UUID productId;
    private String productName;
    private UUID loanOfficerId;
    private String loanOfficerName;
    private UUID branchId;
    private BigDecimal appliedAmount;
    private BigDecimal recommendedAmount;
    private Integer tenureMonths;
    private String purpose;
    private ApplicationStatus status;
    private Boolean checklistVerified;
    private LocalDate siteVisitDate;
    private String siteVisitNotes;
    private String loanOfficerRecommendation;
    private String branchManagerRemarks;
    private String creditCommitteeRemarks;
    private String rejectionReason;
    private String rejectionRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime approvedAt;
    private LocalDateTime rejectedAt;
    private String documentLanguage;

    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }

    public String getApplicationNumber() { return applicationNumber; }
    public void setApplicationNumber(String applicationNumber) { this.applicationNumber = applicationNumber; }

    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }

    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }

    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public UUID getLoanOfficerId() { return loanOfficerId; }
    public void setLoanOfficerId(UUID loanOfficerId) { this.loanOfficerId = loanOfficerId; }

    public String getLoanOfficerName() { return loanOfficerName; }
    public void setLoanOfficerName(String loanOfficerName) { this.loanOfficerName = loanOfficerName; }

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public BigDecimal getAppliedAmount() { return appliedAmount; }
    public void setAppliedAmount(BigDecimal appliedAmount) { this.appliedAmount = appliedAmount; }

    public BigDecimal getRecommendedAmount() { return recommendedAmount; }
    public void setRecommendedAmount(BigDecimal recommendedAmount) { this.recommendedAmount = recommendedAmount; }

    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus status) { this.status = status; }

    public Boolean getChecklistVerified() { return checklistVerified; }
    public void setChecklistVerified(Boolean checklistVerified) { this.checklistVerified = checklistVerified; }

    public LocalDate getSiteVisitDate() { return siteVisitDate; }
    public void setSiteVisitDate(LocalDate siteVisitDate) { this.siteVisitDate = siteVisitDate; }

    public String getSiteVisitNotes() { return siteVisitNotes; }
    public void setSiteVisitNotes(String siteVisitNotes) { this.siteVisitNotes = siteVisitNotes; }

    public String getLoanOfficerRecommendation() { return loanOfficerRecommendation; }
    public void setLoanOfficerRecommendation(String loanOfficerRecommendation) { this.loanOfficerRecommendation = loanOfficerRecommendation; }

    public String getBranchManagerRemarks() { return branchManagerRemarks; }
    public void setBranchManagerRemarks(String branchManagerRemarks) { this.branchManagerRemarks = branchManagerRemarks; }

    public String getCreditCommitteeRemarks() { return creditCommitteeRemarks; }
    public void setCreditCommitteeRemarks(String creditCommitteeRemarks) { this.creditCommitteeRemarks = creditCommitteeRemarks; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getRejectionRemarks() { return rejectionRemarks; }
    public void setRejectionRemarks(String rejectionRemarks) { this.rejectionRemarks = rejectionRemarks; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(LocalDateTime rejectedAt) { this.rejectedAt = rejectedAt; }

    public String getDocumentLanguage() { return documentLanguage; }
    public void setDocumentLanguage(String documentLanguage) { this.documentLanguage = documentLanguage; }
}
