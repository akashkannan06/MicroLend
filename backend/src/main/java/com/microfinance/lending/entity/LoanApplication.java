package com.microfinance.lending.entity;

import com.microfinance.lending.enums.ApplicationStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "application_id", updatable = false, nullable = false)
    private UUID applicationId;

    @Column(name = "application_number", unique = true, nullable = false, length = 50)
    private String applicationNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    private Borrower borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private JlgGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private LoanProduct product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_officer_id", nullable = false)
    private User loanOfficer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(name = "applied_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal appliedAmount;

    @Column(name = "recommended_amount", precision = 12, scale = 2)
    private BigDecimal recommendedAmount;

    @Column(name = "tenure_months", nullable = false)
    private Integer tenureMonths;

    @Column(nullable = false, length = 200)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @Column(name = "checklist_verified")
    private Boolean checklistVerified = false;

    @Column(name = "site_visit_date")
    private LocalDate siteVisitDate;

    @Column(name = "site_visit_notes", columnDefinition = "TEXT")
    private String siteVisitNotes;

    @Column(name = "loan_officer_recommendation", columnDefinition = "TEXT")
    private String loanOfficerRecommendation;

    @Column(name = "branch_manager_remarks", columnDefinition = "TEXT")
    private String branchManagerRemarks;

    @Column(name = "credit_committee_remarks", columnDefinition = "TEXT")
    private String creditCommitteeRemarks;

    @Column(name = "rejection_reason", length = 50)
    private String rejectionReason;

    @Column(name = "rejection_remarks", columnDefinition = "TEXT")
    private String rejectionRemarks;

    @Column(name = "document_language", length = 20)
    private String documentLanguage = "ENGLISH";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    public LoanApplication() {
    }

    public UUID getApplicationId() { return applicationId; }
    public void setApplicationId(UUID applicationId) { this.applicationId = applicationId; }

    public String getApplicationNumber() { return applicationNumber; }
    public void setApplicationNumber(String applicationNumber) { this.applicationNumber = applicationNumber; }

    public Borrower getBorrower() { return borrower; }
    public void setBorrower(Borrower borrower) { this.borrower = borrower; }

    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }

    public LoanProduct getProduct() { return product; }
    public void setProduct(LoanProduct product) { this.product = product; }

    public User getLoanOfficer() { return loanOfficer; }
    public void setLoanOfficer(User loanOfficer) { this.loanOfficer = loanOfficer; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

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

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public LocalDateTime getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(LocalDateTime rejectedAt) { this.rejectedAt = rejectedAt; }
    public String getDocumentLanguage() { return documentLanguage; }
    public void setDocumentLanguage(String documentLanguage) { this.documentLanguage = documentLanguage; }
}
