package com.microfinance.lending.dto.report;

import java.math.BigDecimal;

public class ShareholderDto {
    private BigDecimal totalAum;
    private BigDecimal par30;
    private BigDecimal par90;
    private BigDecimal netIncome;
    private BigDecimal returnOnAssets;

    public BigDecimal getTotalAum() {
        return this.totalAum;
    }

    public void setTotalAum(BigDecimal totalAum) {
        this.totalAum = totalAum;
    }

    public BigDecimal getPar30() {
        return this.par30;
    }

    public void setPar30(BigDecimal par30) {
        this.par30 = par30;
    }

    public BigDecimal getPar90() {
        return this.par90;
    }

    public void setPar90(BigDecimal par90) {
        this.par90 = par90;
    }

    public BigDecimal getNetIncome() {
        return this.netIncome;
    }

    public void setNetIncome(BigDecimal netIncome) {
        this.netIncome = netIncome;
    }

    public BigDecimal getReturnOnAssets() {
        return this.returnOnAssets;
    }

    public void setReturnOnAssets(BigDecimal returnOnAssets) {
        this.returnOnAssets = returnOnAssets;
    }

}