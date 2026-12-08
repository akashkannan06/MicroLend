package com.microfinance.lending.dto;

import com.microfinance.lending.enums.ReferenceType;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class JournalEntryResponse {
    private UUID entryId;
    private LocalDate entryDate;
    private ReferenceType referenceType;
    private UUID referenceId;
    private String description;
    private LocalDateTime createdAt;
    private List<JournalEntryLineResponse> lines;

    public UUID getEntryId() { return entryId; }
    public void setEntryId(UUID entryId) { this.entryId = entryId; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public ReferenceType getReferenceType() { return referenceType; }
    public void setReferenceType(ReferenceType referenceType) { this.referenceType = referenceType; }
    public UUID getReferenceId() { return referenceId; }
    public void setReferenceId(UUID referenceId) { this.referenceId = referenceId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<JournalEntryLineResponse> getLines() { return lines; }
    public void setLines(List<JournalEntryLineResponse> lines) { this.lines = lines; }
}
