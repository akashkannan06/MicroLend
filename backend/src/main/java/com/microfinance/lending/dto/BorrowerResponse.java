package com.microfinance.lending.dto;

import com.microfinance.lending.enums.Gender;
import com.microfinance.lending.enums.KycStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class BorrowerResponse {

    private UUID id;
    private String brn;
    private String fullName;
    private String mobile;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String addressVillage;
    private String addressDistrict;
    private String addressState;
    private String pincode;
    private BigDecimal incomeMonthly;
    private String occupationType;
    private Integer householdMembers;
    private BigDecimal householdAnnualExpenses;
    private Integer cibilScore;
    private LocalDate creditBureauDate;
    private KycStatus kycStatus;
    private String kycRejectionReason;

    public BorrowerResponse() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getBrn() { return brn; }
    public void setBrn(String brn) { this.brn = brn; }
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
    public BigDecimal getIncomeMonthly() { return incomeMonthly; }
    public void setIncomeMonthly(BigDecimal incomeMonthly) { this.incomeMonthly = incomeMonthly; }
    public String getOccupationType() { return occupationType; }
    public void setOccupationType(String occupationType) { this.occupationType = occupationType; }
    public Integer getHouseholdMembers() { return householdMembers; }
    public void setHouseholdMembers(Integer householdMembers) { this.householdMembers = householdMembers; }
    public BigDecimal getHouseholdAnnualExpenses() { return householdAnnualExpenses; }
    public void setHouseholdAnnualExpenses(BigDecimal householdAnnualExpenses) { this.householdAnnualExpenses = householdAnnualExpenses; }
    public Integer getCibilScore() { return cibilScore; }
    public void setCibilScore(Integer cibilScore) { this.cibilScore = cibilScore; }
    public LocalDate getCreditBureauDate() { return creditBureauDate; }
    public void setCreditBureauDate(LocalDate creditBureauDate) { this.creditBureauDate = creditBureauDate; }
    public KycStatus getKycStatus() { return kycStatus; }
    public void setKycStatus(KycStatus kycStatus) { this.kycStatus = kycStatus; }
    public String getKycRejectionReason() { return kycRejectionReason; }
    public void setKycRejectionReason(String kycRejectionReason) { this.kycRejectionReason = kycRejectionReason; }
}
