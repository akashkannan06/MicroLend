package com.microfinance.lending.entity;

import com.microfinance.lending.enums.DpdBucket;
import com.microfinance.lending.enums.NpaClassification;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "delinquency_records")
public class DelinquencyRecord {

    @Id
    @GeneratedValue
    private UUID delinquencyId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false, unique = true)
    private Loan loan;

    @Column(name = "calculation_date", nullable = false)
    private LocalDate calculationDate;

    @Column(name = "days_past_due", nullable = false)
    private int daysPastDue;

    @Column(name = "overdue_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal overdueAmount;

    @Column(name = "outstanding_principal", precision = 15, scale = 2, nullable = false)
    private BigDecimal outstandingPrincipal;

    @Column(name = "accrued_interest", precision = 15, scale = 2, nullable = false)
    private BigDecimal accruedInterest;

    @Enumerated(EnumType.STRING)
    @Column(name = "dpd_bucket", nullable = false, length = 30)
    private DpdBucket dpdBucket;

    @Enumerated(EnumType.STRING)
    @Column(name = "npa_classification", nullable = false, length = 30)
    private NpaClassification npaClassification;

    @Column(name = "first_overdue_date")
    private LocalDate firstOverdueDate;

    @Column(name = "last_payment_date")
    private LocalDate lastPaymentDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public DelinquencyRecord() {}

    public UUID getDelinquencyId() { return delinquencyId; }
    public void setDelinquencyId(UUID delinquencyId) { this.delinquencyId = delinquencyId; }

    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }

    public LocalDate getCalculationDate() { return calculationDate; }
    public void setCalculationDate(LocalDate calculationDate) { this.calculationDate = calculationDate; }

    public int getDaysPastDue() { return daysPastDue; }
    public void setDaysPastDue(int daysPastDue) { this.daysPastDue = daysPastDue; }

    public BigDecimal getOverdueAmount() { return overdueAmount; }
    public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }

    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { this.outstandingPrincipal = outstandingPrincipal; }

    public BigDecimal getAccruedInterest() { return accruedInterest; }
    public void setAccruedInterest(BigDecimal accruedInterest) { this.accruedInterest = accruedInterest; }

    public DpdBucket getDpdBucket() { return dpdBucket; }
    public void setDpdBucket(DpdBucket dpdBucket) { this.dpdBucket = dpdBucket; }

    public NpaClassification getNpaClassification() { return npaClassification; }
    public void setNpaClassification(NpaClassification npaClassification) { this.npaClassification = npaClassification; }

    public LocalDate getFirstOverdueDate() { return firstOverdueDate; }
    public void setFirstOverdueDate(LocalDate firstOverdueDate) { this.firstOverdueDate = firstOverdueDate; }

    public LocalDate getLastPaymentDate() { return lastPaymentDate; }
    public void setLastPaymentDate(LocalDate lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
