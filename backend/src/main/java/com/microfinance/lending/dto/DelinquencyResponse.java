package com.microfinance.lending.dto;

import com.microfinance.lending.enums.DpdBucket;
import com.microfinance.lending.enums.NpaClassification;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class DelinquencyResponse {
    private UUID delinquencyId;
    private UUID loanId;
    private String borrowerName;
    private LocalDate calculationDate;
    private int daysPastDue;
    private BigDecimal overdueAmount;
    private BigDecimal outstandingPrincipal;
    private BigDecimal accruedInterest;
    private DpdBucket dpdBucket;
    private NpaClassification npaClassification;
    private LocalDate firstOverdueDate;
    private LocalDate lastPaymentDate;
    private LocalDateTime updatedAt;

    public DelinquencyResponse() {}

    public UUID getDelinquencyId() { return delinquencyId; }
    public void setDelinquencyId(UUID delinquencyId) { this.delinquencyId = delinquencyId; }
    public UUID getLoanId() { return loanId; }
    public void setLoanId(UUID loanId) { this.loanId = loanId; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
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
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
