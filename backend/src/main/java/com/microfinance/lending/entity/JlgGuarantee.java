package com.microfinance.lending.entity;

import com.microfinance.lending.enums.GuaranteeStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "group_guarantees")
public class JlgGuarantee {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "guarantee_id", updatable = false, nullable = false)
    private UUID guaranteeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private JlgGroup group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guarantor_id", nullable = false)
    private Borrower guarantor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guaranteed_borrower_id", nullable = false)
    private Borrower guaranteedBorrower;

    @Column(name = "guarantee_date", nullable = false)
    private LocalDate guaranteeDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private GuaranteeStatus status;

    @Column(name = "consent_metadata", columnDefinition = "TEXT")
    private String consentMetadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public JlgGuarantee() {}

    public UUID getGuaranteeId() { return guaranteeId; }
    public void setGuaranteeId(UUID guaranteeId) { this.guaranteeId = guaranteeId; }
    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }
    public Borrower getGuarantor() { return guarantor; }
    public void setGuarantor(Borrower guarantor) { this.guarantor = guarantor; }
    public Borrower getGuaranteedBorrower() { return guaranteedBorrower; }
    public void setGuaranteedBorrower(Borrower guaranteedBorrower) { this.guaranteedBorrower = guaranteedBorrower; }
    public LocalDate getGuaranteeDate() { return guaranteeDate; }
    public void setGuaranteeDate(LocalDate guaranteeDate) { this.guaranteeDate = guaranteeDate; }
    public GuaranteeStatus getStatus() { return status; }
    public void setStatus(GuaranteeStatus status) { this.status = status; }
    public String getConsentMetadata() { return consentMetadata; }
    public void setConsentMetadata(String consentMetadata) { this.consentMetadata = consentMetadata; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
