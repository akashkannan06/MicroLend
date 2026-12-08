package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public class BorrowerUpdateRequest {

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Invalid mobile number")
    private String mobile;

    @NotBlank(message = "Village is required")
    private String addressVillage;

    @NotBlank(message = "District is required")
    private String addressDistrict;

    @NotBlank(message = "State is required")
    private String addressState;

    @NotBlank(message = "Pincode is required")
    @Pattern(regexp = "^[1-9][0-9]{5}$", message = "Invalid pincode")
    private String pincode;

    @Positive(message = "Monthly income must be positive")
    @DecimalMin(value = "1500.0", message = "Income too low")
    private BigDecimal incomeMonthly;

    @NotBlank(message = "Occupation type is required")
    private String occupationType;

    private Integer householdMembers;
    private BigDecimal householdAnnualExpenses;

    public BorrowerUpdateRequest() {}

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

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
