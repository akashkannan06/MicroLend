package com.microfinance.lending.entity;

import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.RepaymentFrequency;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "loan_products", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"product_code", "version"})
})
public class LoanProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id", updatable = false, nullable = false)
    private UUID productId;

    @Column(name = "product_code", nullable = false, length = 50)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "min_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal minAmount;

    @Column(name = "max_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal maxAmount;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "interest_method", nullable = false, length = 50)
    private InterestMethod interestMethod;

    @Convert(converter = com.microfinance.lending.config.IntegerListConverter.class)
    @Column(name = "tenure_months_options", nullable = false, columnDefinition = "TEXT")
    private List<Integer> tenureMonthsOptions;

    @Enumerated(EnumType.STRING)
    @Column(name = "repayment_frequency", nullable = false, length = 50)
    private RepaymentFrequency repaymentFrequency;

    @Column(name = "processing_fee_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal processingFeePct;

    @Column(name = "insurance_premium_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal insurancePremiumPct;

    @Column(name = "cycle_number")
    private Integer cycleNumber;

    @Column(name = "min_cibil_score")
    private Integer minCibilScore;

    @Column(name = "min_membership_months")
    private Integer minMembershipMonths;

    @Column(name = "max_dpd")
    private Integer maxDpd;

    @Column(name = "version", nullable = false)
    private Integer version = 1;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    public LoanProduct() {}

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
