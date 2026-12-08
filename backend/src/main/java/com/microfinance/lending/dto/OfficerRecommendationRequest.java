package com.microfinance.lending.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OfficerRecommendationRequest {

    @NotNull(message = "Site visit date is required")
    private LocalDate siteVisitDate;

    @NotBlank(message = "Site visit notes are required")
    private String siteVisitNotes;

    @NotNull(message = "Recommended amount is required")
    @DecimalMin(value = "0.01", message = "Recommended amount must be greater than zero")
    private BigDecimal recommendedAmount;

    @NotBlank(message = "Loan officer recommendation is required")
    private String recommendation;

    public LocalDate getSiteVisitDate() { return siteVisitDate; }
    public void setSiteVisitDate(LocalDate siteVisitDate) { this.siteVisitDate = siteVisitDate; }
    public String getSiteVisitNotes() { return siteVisitNotes; }
    public void setSiteVisitNotes(String siteVisitNotes) { this.siteVisitNotes = siteVisitNotes; }
    public BigDecimal getRecommendedAmount() { return recommendedAmount; }
    public void setRecommendedAmount(BigDecimal recommendedAmount) { this.recommendedAmount = recommendedAmount; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
}
