package com.microfinance.lending.dto;

import com.microfinance.lending.enums.Gender;
import com.microfinance.lending.validation.Aadhaar;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Past;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BorrowerRegistrationRequest {

    @NotBlank(message = "Aadhaar number is required")
    @Aadhaar
    private String aadhaarNumber;

    @NotBlank(message = "PAN number is required")
    @Pattern(regexp = "[A-Z]{5}[0-9]{4}[A-Z]{1}", message = "Invalid PAN format")
    private String panNumber;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number")
    private String mobile;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotBlank(message = "Village is required")
    private String addressVillage;

    @NotBlank(message = "District is required")
    private String addressDistrict;

    @NotBlank(message = "State is required")
    private String addressState;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid pincode")
    private String pincode;

    @NotNull(message = "Monthly income is required")
    @Positive(message = "Monthly income must be positive")
    @jakarta.validation.constraints.DecimalMin(value = "1500.0", message = "Income too low")
    private BigDecimal incomeMonthly;

    @NotBlank(message = "Occupation type is required")
    private String occupationType;

    private Integer householdMembers = 0;

    private BigDecimal householdAnnualExpenses = BigDecimal.ZERO;

    public BorrowerRegistrationRequest() {}

    public String getAadhaarNumber() { return aadhaarNumber; }
    public void setAadhaarNumber(String aadhaarNumber) { this.aadhaarNumber = aadhaarNumber; }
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
    public BigDecimal getIncomeMonthly() { return incomeMonthly; }
    public void setIncomeMonthly(BigDecimal incomeMonthly) { this.incomeMonthly = incomeMonthly; }
    public String getOccupationType() { return occupationType; }
    public void setOccupationType(String occupationType) { this.occupationType = occupationType; }
    public Integer getHouseholdMembers() { return householdMembers; }
    public void setHouseholdMembers(Integer householdMembers) { this.householdMembers = householdMembers; }
    public BigDecimal getHouseholdAnnualExpenses() { return householdAnnualExpenses; }
    public void setHouseholdAnnualExpenses(BigDecimal householdAnnualExpenses) { this.householdAnnualExpenses = householdAnnualExpenses; }
}
