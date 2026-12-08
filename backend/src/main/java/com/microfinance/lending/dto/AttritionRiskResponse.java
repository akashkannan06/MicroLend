package com.microfinance.lending.dto;

import java.math.BigDecimal;

public class AttritionRiskResponse {
    private BigDecimal riskScore;
    private String riskBand;
    private String breakdown;

    public BigDecimal getRiskScore() { return riskScore; }
    public void setRiskScore(BigDecimal riskScore) { this.riskScore = riskScore; }
    public String getRiskBand() { return riskBand; }
    public void setRiskBand(String riskBand) { this.riskBand = riskBand; }
    public String getBreakdown() { return breakdown; }
    public void setBreakdown(String breakdown) { this.breakdown = breakdown; }
}
