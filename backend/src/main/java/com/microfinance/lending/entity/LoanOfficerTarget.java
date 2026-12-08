package com.microfinance.lending.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_officer_targets", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"officer_id", "target_month", "target_year"})
})
public class LoanOfficerTarget {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "target_id", updatable = false, nullable = false)
    private UUID targetId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id", nullable = false)
    private User officer;

    @Column(name = "target_month", nullable = false)
    private Integer targetMonth;

    @Column(name = "target_year", nullable = false)
    private Integer targetYear;

    @Column(name = "target_disbursement_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal targetDisbursementAmount;

    @Column(name = "target_loan_count", nullable = false)
    private Integer targetLoanCount;

    @Column(name = "target_collection_efficiency", nullable = false, precision = 5, scale = 2)
    private BigDecimal targetCollectionEfficiency;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public LoanOfficerTarget() {}

    public UUID getTargetId() { return targetId; }
    public void setTargetId(UUID targetId) { this.targetId = targetId; }

    public User getOfficer() { return officer; }
    public void setOfficer(User officer) { this.officer = officer; }

    public Integer getTargetMonth() { return targetMonth; }
    public void setTargetMonth(Integer targetMonth) { this.targetMonth = targetMonth; }

    public Integer getTargetYear() { return targetYear; }
    public void setTargetYear(Integer targetYear) { this.targetYear = targetYear; }

    public BigDecimal getTargetDisbursementAmount() { return targetDisbursementAmount; }
    public void setTargetDisbursementAmount(BigDecimal targetDisbursementAmount) { this.targetDisbursementAmount = targetDisbursementAmount; }

    public Integer getTargetLoanCount() { return targetLoanCount; }
    public void setTargetLoanCount(Integer targetLoanCount) { this.targetLoanCount = targetLoanCount; }

    public BigDecimal getTargetCollectionEfficiency() { return targetCollectionEfficiency; }
    public void setTargetCollectionEfficiency(BigDecimal targetCollectionEfficiency) { this.targetCollectionEfficiency = targetCollectionEfficiency; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
