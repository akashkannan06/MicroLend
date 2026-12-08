package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class LoanOfficerProfileResponse {
    private UUID profileId;
    private UUID userId;
    private String username;
    private String territory;
    private BigDecimal performanceScore;
    private Integer activeLoanCount;

    public UUID getProfileId() { return profileId; }
    public void setProfileId(UUID profileId) { this.profileId = profileId; }
    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getTerritory() { return territory; }
    public void setTerritory(String territory) { this.territory = territory; }
    public BigDecimal getPerformanceScore() { return performanceScore; }
    public void setPerformanceScore(BigDecimal performanceScore) { this.performanceScore = performanceScore; }
    public Integer getActiveLoanCount() { return activeLoanCount; }
    public void setActiveLoanCount(Integer activeLoanCount) { this.activeLoanCount = activeLoanCount; }
}
