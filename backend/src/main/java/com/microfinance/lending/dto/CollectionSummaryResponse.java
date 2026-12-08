package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CollectionSummaryResponse {

    private UUID officerId;
    private String officerName;
    private LocalDate summaryDate;
    private int totalVisitsPlanned;
    private int completedCollections;
    private int missedCollections;
    private int partialCollections;
    private BigDecimal expectedAmount;
    private BigDecimal collectedAmount;
    private BigDecimal pendingAmount;

    // Getters and Setters
    public UUID getOfficerId() { return officerId; }
    public void setOfficerId(UUID officerId) { this.officerId = officerId; }

    public String getOfficerName() { return officerName; }
    public void setOfficerName(String officerName) { this.officerName = officerName; }

    public LocalDate getSummaryDate() { return summaryDate; }
    public void setSummaryDate(LocalDate summaryDate) { this.summaryDate = summaryDate; }

    public int getTotalVisitsPlanned() { return totalVisitsPlanned; }
    public void setTotalVisitsPlanned(int totalVisitsPlanned) { this.totalVisitsPlanned = totalVisitsPlanned; }

    public int getCompletedCollections() { return completedCollections; }
    public void setCompletedCollections(int completedCollections) { this.completedCollections = completedCollections; }

    public int getMissedCollections() { return missedCollections; }
    public void setMissedCollections(int missedCollections) { this.missedCollections = missedCollections; }

    public int getPartialCollections() { return partialCollections; }
    public void setPartialCollections(int partialCollections) { this.partialCollections = partialCollections; }

    public BigDecimal getExpectedAmount() { return expectedAmount; }
    public void setExpectedAmount(BigDecimal expectedAmount) { this.expectedAmount = expectedAmount; }

    public BigDecimal getCollectedAmount() { return collectedAmount; }
    public void setCollectedAmount(BigDecimal collectedAmount) { this.collectedAmount = collectedAmount; }

    public BigDecimal getPendingAmount() { return pendingAmount; }
    public void setPendingAmount(BigDecimal pendingAmount) { this.pendingAmount = pendingAmount; }
}
