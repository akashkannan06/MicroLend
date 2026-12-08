package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class ParMetricsResponse {
    private UUID branchId;
    private long totalActiveLoans;
    private BigDecimal totalOutstandingPortfolio;
    private BigDecimal par30Amount;
    private BigDecimal par30Ratio;
    private BigDecimal par60Amount;
    private BigDecimal par60Ratio;
    private BigDecimal par90Amount;
    private BigDecimal par90Ratio;

    public ParMetricsResponse() {}

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public long getTotalActiveLoans() { return totalActiveLoans; }
    public void setTotalActiveLoans(long totalActiveLoans) { this.totalActiveLoans = totalActiveLoans; }

    public BigDecimal getTotalOutstandingPortfolio() { return totalOutstandingPortfolio; }
    public void setTotalOutstandingPortfolio(BigDecimal totalOutstandingPortfolio) { this.totalOutstandingPortfolio = totalOutstandingPortfolio; }

    public BigDecimal getPar30Amount() { return par30Amount; }
    public void setPar30Amount(BigDecimal par30Amount) { this.par30Amount = par30Amount; }

    public BigDecimal getPar30Ratio() { return par30Ratio; }
    public void setPar30Ratio(BigDecimal par30Ratio) { this.par30Ratio = par30Ratio; }

    public BigDecimal getPar60Amount() { return par60Amount; }
    public void setPar60Amount(BigDecimal par60Amount) { this.par60Amount = par60Amount; }

    public BigDecimal getPar60Ratio() { return par60Ratio; }
    public void setPar60Ratio(BigDecimal par60Ratio) { this.par60Ratio = par60Ratio; }

    public BigDecimal getPar90Amount() { return par90Amount; }
    public void setPar90Amount(BigDecimal par90Amount) { this.par90Amount = par90Amount; }

    public BigDecimal getPar90Ratio() { return par90Ratio; }
    public void setPar90Ratio(BigDecimal par90Ratio) { this.par90Ratio = par90Ratio; }
}
