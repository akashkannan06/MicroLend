package com.microfinance.lending.entity;

import com.microfinance.lending.enums.EwsRiskLevel;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ews_scores")
public class EwsScore {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "ews_id", updatable = false, nullable = false)
    private UUID ewsId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(name = "dpd_trend_score", nullable = false)
    private Integer dpdTrendScore;

    @Column(name = "payment_irregularity_score", nullable = false)
    private Integer paymentIrregularityScore;

    @Column(name = "bureau_alert_score", nullable = false)
    private Integer bureauAlertScore;

    @Column(name = "total_score", nullable = false)
    private Integer totalScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private EwsRiskLevel riskLevel;

    @CreationTimestamp
    @Column(name = "calculated_at", nullable = false, updatable = false)
    private LocalDateTime calculatedAt;

    public EwsScore() {}

    // Getters and Setters
    public UUID getEwsId() { return ewsId; }
    public void setEwsId(UUID ewsId) { this.ewsId = ewsId; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public Integer getDpdTrendScore() { return dpdTrendScore; }
    public void setDpdTrendScore(Integer dpdTrendScore) { this.dpdTrendScore = dpdTrendScore; }
    public Integer getPaymentIrregularityScore() { return paymentIrregularityScore; }
    public void setPaymentIrregularityScore(Integer paymentIrregularityScore) { this.paymentIrregularityScore = paymentIrregularityScore; }
    public Integer getBureauAlertScore() { return bureauAlertScore; }
    public void setBureauAlertScore(Integer bureauAlertScore) { this.bureauAlertScore = bureauAlertScore; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public EwsRiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(EwsRiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}
