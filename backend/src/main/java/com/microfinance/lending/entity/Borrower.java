package com.microfinance.lending.entity;

import com.microfinance.lending.enums.Gender;
import com.microfinance.lending.enums.KycStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.FetchType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "borrowers")
public class Borrower {

    @Id
    @Column(name = "borrower_id")
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String brn;

    @Column(name = "aadhaar_hash", nullable = false, length = 64)
    private String aadhaarHash;

    @Column(name = "pan_number", unique = true, length = 255)
    private String panNumber;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 20)
    private String mobile;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gender gender;

    @Column(name = "address_village", nullable = false, length = 100)
    private String addressVillage;

    @Column(name = "address_district", nullable = false, length = 100)
    private String addressDistrict;

    @Column(name = "address_state", nullable = false, length = 100)
    private String addressState;

    @Column(nullable = false, length = 10)
    private String pincode;

    @Column(name = "household_members")
    private Integer householdMembers = 0;

    @Column(name = "household_annual_expenses", precision = 12, scale = 2)
    private BigDecimal householdAnnualExpenses = BigDecimal.ZERO;

    @Column(name = "income_monthly", nullable = false, precision = 10, scale = 2)
    private BigDecimal incomeMonthly;

    @Column(name = "occupation_type", nullable = false, length = 100)
    private String occupationType;

    @Column(name = "cibil_score")
    private Integer cibilScore;

    @Column(name = "credit_bureau_date")
    private LocalDate creditBureauDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false, length = 50)
    private KycStatus kycStatus = KycStatus.PENDING;

    @Column(name = "kyc_rejection_reason", length = 255)
    private String kycRejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BorrowerDocument> documents = new ArrayList<>();

    public Borrower() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getBrn() { return brn; }
    public void setBrn(String brn) { this.brn = brn; }
    public String getAadhaarHash() { return aadhaarHash; }
    public void setAadhaarHash(String aadhaarHash) { this.aadhaarHash = aadhaarHash; }
    public String getPanNumber() { return panNumber; }
    public void setPanNumber(String panNumber) { this.panNumber = panNumber; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getAddressVillage() { return addressVillage; }
    public void setAddressVillage(String addressVillage) { this.addressVillage = addressVillage; }
    public String getAddressDistrict() { return addressDistrict; }
    public void setAddressDistrict(String addressDistrict) { this.addressDistrict = addressDistrict; }
    public String getAddressState() { return addressState; }
    public void setAddressState(String addressState) { this.addressState = addressState; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public Integer getHouseholdMembers() { return householdMembers; }
    public void setHouseholdMembers(Integer householdMembers) { this.householdMembers = householdMembers; }
    public BigDecimal getHouseholdAnnualExpenses() { return householdAnnualExpenses; }
    public void setHouseholdAnnualExpenses(BigDecimal householdAnnualExpenses) { this.householdAnnualExpenses = householdAnnualExpenses; }
    public BigDecimal getIncomeMonthly() { return incomeMonthly; }
    public void setIncomeMonthly(BigDecimal incomeMonthly) { this.incomeMonthly = incomeMonthly; }
    public String getOccupationType() { return occupationType; }
    public void setOccupationType(String occupationType) { this.occupationType = occupationType; }
    public Integer getCibilScore() { return cibilScore; }
    public void setCibilScore(Integer cibilScore) { this.cibilScore = cibilScore; }
    public LocalDate getCreditBureauDate() { return creditBureauDate; }
    public void setCreditBureauDate(LocalDate creditBureauDate) { this.creditBureauDate = creditBureauDate; }
    public KycStatus getKycStatus() { return kycStatus; }
    public void setKycStatus(KycStatus kycStatus) { this.kycStatus = kycStatus; }
    public String getKycRejectionReason() { return kycRejectionReason; }
    public void setKycRejectionReason(String kycRejectionReason) { this.kycRejectionReason = kycRejectionReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<BorrowerDocument> getDocuments() { return documents; }
    public void setDocuments(List<BorrowerDocument> documents) { this.documents = documents; }
    
    public void addDocument(BorrowerDocument document) {
        documents.add(document);
        document.setBorrower(this);
    }
}
