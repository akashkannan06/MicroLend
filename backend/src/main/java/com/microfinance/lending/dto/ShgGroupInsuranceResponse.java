package com.microfinance.lending.dto;

import com.microfinance.lending.enums.PolicyStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ShgGroupInsuranceResponse {
    private UUID policyId;
    private UUID groupId;
    private String masterPolicyNumber;
    private String providerName;
    private BigDecimal coveragePerMember;
    private BigDecimal totalPremium;
    private LocalDate startDate;
    private LocalDate endDate;
    private PolicyStatus status;

    // Getters and Setters
    public UUID getPolicyId() { return policyId; }
    public void setPolicyId(UUID policyId) { this.policyId = policyId; }
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public String getMasterPolicyNumber() { return masterPolicyNumber; }
    public void setMasterPolicyNumber(String masterPolicyNumber) { this.masterPolicyNumber = masterPolicyNumber; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public BigDecimal getCoveragePerMember() { return coveragePerMember; }
    public void setCoveragePerMember(BigDecimal coveragePerMember) { this.coveragePerMember = coveragePerMember; }
    public BigDecimal getTotalPremium() { return totalPremium; }
    public void setTotalPremium(BigDecimal totalPremium) { this.totalPremium = totalPremium; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public PolicyStatus getStatus() { return status; }
    public void setStatus(PolicyStatus status) { this.status = status; }
}
