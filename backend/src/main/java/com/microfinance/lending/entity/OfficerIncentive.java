package com.microfinance.lending.entity;

import com.microfinance.lending.enums.IncentiveStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "officer_incentives")
public class OfficerIncentive {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "incentive_id", updatable = false, nullable = false)
    private UUID incentiveId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id", nullable = false)
    private User officer;

    @Column(name = "target_month", nullable = false)
    private Integer targetMonth;

    @Column(name = "target_year", nullable = false)
    private Integer targetYear;

    @Column(name = "calculated_incentive", nullable = false, precision = 15, scale = 2)
    private BigDecimal calculatedIncentive;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private IncentiveStatus status = IncentiveStatus.CALCULATED;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public OfficerIncentive() {}

    public UUID getIncentiveId() { return incentiveId; }
    public void setIncentiveId(UUID incentiveId) { this.incentiveId = incentiveId; }

    public User getOfficer() { return officer; }
    public void setOfficer(User officer) { this.officer = officer; }

    public Integer getTargetMonth() { return targetMonth; }
    public void setTargetMonth(Integer targetMonth) { this.targetMonth = targetMonth; }

    public Integer getTargetYear() { return targetYear; }
    public void setTargetYear(Integer targetYear) { this.targetYear = targetYear; }

    public BigDecimal getCalculatedIncentive() { return calculatedIncentive; }
    public void setCalculatedIncentive(BigDecimal calculatedIncentive) { this.calculatedIncentive = calculatedIncentive; }

    public IncentiveStatus getStatus() { return status; }
    public void setStatus(IncentiveStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
