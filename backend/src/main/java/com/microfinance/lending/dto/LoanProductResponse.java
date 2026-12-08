package com.microfinance.lending.dto;

import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.RepaymentFrequency;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class LoanProductResponse {
    private UUID productId;
    private String productCode;
    private String productName;
    private String description;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private BigDecimal interestRate;
    private InterestMethod interestMethod;
    private List<Integer> tenureMonthsOptions;
    private RepaymentFrequency repaymentFrequency;
    private BigDecimal processingFeePct;
    private BigDecimal insurancePremiumPct;
    private Integer cycleNumber;

    // Eligibility rules
    private Integer minCibilScore;
    private Integer minMembershipMonths;
    private Integer maxDpd;

    // Status and Version
    private Integer version;
    private Boolean isActive;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public LoanProductResponse() {}

    public UUID getProductId() { return productId; }
    public void setProductId(UUID productId) { this.productId = productId; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public InterestMethod getInterestMethod() { return interestMethod; }
    public void setInterestMethod(InterestMethod interestMethod) { this.interestMethod = interestMethod; }
    public List<Integer> getTenureMonthsOptions() { return tenureMonthsOptions; }
    public void setTenureMonthsOptions(List<Integer> tenureMonthsOptions) { this.tenureMonthsOptions = tenureMonthsOptions; }
    public RepaymentFrequency getRepaymentFrequency() { return repaymentFrequency; }
    public void setRepaymentFrequency(RepaymentFrequency repaymentFrequency) { this.repaymentFrequency = repaymentFrequency; }
    public BigDecimal getProcessingFeePct() { return processingFeePct; }
    public void setProcessingFeePct(BigDecimal processingFeePct) { this.processingFeePct = processingFeePct; }
    public BigDecimal getInsurancePremiumPct() { return insurancePremiumPct; }
    public void setInsurancePremiumPct(BigDecimal insurancePremiumPct) { this.insurancePremiumPct = insurancePremiumPct; }
    public Integer getCycleNumber() { return cycleNumber; }
    public void setCycleNumber(Integer cycleNumber) { this.cycleNumber = cycleNumber; }
    public Integer getMinCibilScore() { return minCibilScore; }
    public void setMinCibilScore(Integer minCibilScore) { this.minCibilScore = minCibilScore; }
    public Integer getMinMembershipMonths() { return minMembershipMonths; }
    public void setMinMembershipMonths(Integer minMembershipMonths) { this.minMembershipMonths = minMembershipMonths; }
    public Integer getMaxDpd() { return maxDpd; }
    public void setMaxDpd(Integer maxDpd) { this.maxDpd = maxDpd; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
