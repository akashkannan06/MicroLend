package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class OutstandingResponse {

    private BigDecimal outstandingPrincipal;
    private BigDecimal accruedInterest;
    private BigDecimal totalOutstanding;
    private BigDecimal totalPaid;
    private Integer totalInstallments;
    private Integer paidInstallments;
    private Integer pendingInstallments;

    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { this.outstandingPrincipal = outstandingPrincipal; }
    public BigDecimal getAccruedInterest() { return accruedInterest; }
    public void setAccruedInterest(BigDecimal accruedInterest) { this.accruedInterest = accruedInterest; }
    public BigDecimal getTotalOutstanding() { return totalOutstanding; }
    public void setTotalOutstanding(BigDecimal totalOutstanding) { this.totalOutstanding = totalOutstanding; }
    public BigDecimal getTotalPaid() { return totalPaid; }
    public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }
    public Integer getTotalInstallments() { return totalInstallments; }
    public void setTotalInstallments(Integer totalInstallments) { this.totalInstallments = totalInstallments; }
    public Integer getPaidInstallments() { return paidInstallments; }
    public void setPaidInstallments(Integer paidInstallments) { this.paidInstallments = paidInstallments; }
    public Integer getPendingInstallments() { return pendingInstallments; }
    public void setPendingInstallments(Integer pendingInstallments) { this.pendingInstallments = pendingInstallments; }
}
