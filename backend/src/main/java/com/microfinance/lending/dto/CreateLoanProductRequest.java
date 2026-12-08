package com.microfinance.lending.dto;

import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.RepaymentFrequency;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.util.List;

public class CreateLoanProductRequest {

    @NotBlank(message = "Product code is required")
    private String productCode;

    @NotBlank(message = "Product name is required")
    private String productName;

    private String description;

    @NotNull(message = "Minimum amount is required")
    @DecimalMin(value = "0.01", message = "Minimum amount must be greater than zero")
    private BigDecimal minAmount;

    @NotNull(message = "Maximum amount is required")
    @DecimalMin(value = "0.01", message = "Maximum amount must be greater than zero")
    private BigDecimal maxAmount;

    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "0.0", message = "Interest rate must be zero or positive")
    @DecimalMax(value = "100.0", message = "Interest rate cannot exceed 100")
    private BigDecimal interestRate;

    @NotNull(message = "Interest method is required")
    private InterestMethod interestMethod;

    @NotEmpty(message = "Tenure options must not be empty")
    private List<Integer> tenureMonthsOptions;

    @NotNull(message = "Repayment frequency is required")
    private RepaymentFrequency repaymentFrequency;

    @NotNull(message = "Processing fee percentage is required")
    @DecimalMin(value = "0.0", message = "Processing fee must be zero or positive")
    @DecimalMax(value = "100.0", message = "Processing fee cannot exceed 100")
    private BigDecimal processingFeePct;

    @NotNull(message = "Insurance premium percentage is required")
    @DecimalMin(value = "0.0", message = "Insurance premium must be zero or positive")
    @DecimalMax(value = "100.0", message = "Insurance premium cannot exceed 100")
    private BigDecimal insurancePremiumPct;

    private Integer cycleNumber;

    private Integer minCibilScore;
    private Integer minMembershipMonths;
    private Integer maxDpd;
    
    public CreateLoanProductRequest() {}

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
}
