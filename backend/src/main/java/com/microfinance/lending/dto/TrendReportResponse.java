package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class TrendReportResponse {
    private long totalActiveLoans;
    private long delinquentLoansCount;
    private long npaCount;
    private BigDecimal par30Amount;
    private BigDecimal par60Amount;
    private BigDecimal par90Amount;
    private BigDecimal totalOverdueAmount;
    private BigDecimal npaOutstandingAmount;

    public TrendReportResponse() {}

    // Getters and Setters
    public long getTotalActiveLoans() { return totalActiveLoans; }
    public void setTotalActiveLoans(long totalActiveLoans) { this.totalActiveLoans = totalActiveLoans; }
    public long getDelinquentLoansCount() { return delinquentLoansCount; }
    public void setDelinquentLoansCount(long delinquentLoansCount) { this.delinquentLoansCount = delinquentLoansCount; }
    public long getNpaCount() { return npaCount; }
    public void setNpaCount(long npaCount) { this.npaCount = npaCount; }
    public BigDecimal getPar30Amount() { return par30Amount; }
    public void setPar30Amount(BigDecimal par30Amount) { this.par30Amount = par30Amount; }
    public BigDecimal getPar60Amount() { return par60Amount; }
    public void setPar60Amount(BigDecimal par60Amount) { this.par60Amount = par60Amount; }
    public BigDecimal getPar90Amount() { return par90Amount; }
    public void setPar90Amount(BigDecimal par90Amount) { this.par90Amount = par90Amount; }
    public BigDecimal getTotalOverdueAmount() { return totalOverdueAmount; }
    public void setTotalOverdueAmount(BigDecimal totalOverdueAmount) { this.totalOverdueAmount = totalOverdueAmount; }
    public BigDecimal getNpaOutstandingAmount() { return npaOutstandingAmount; }
    public void setNpaOutstandingAmount(BigDecimal npaOutstandingAmount) { this.npaOutstandingAmount = npaOutstandingAmount; }
}
