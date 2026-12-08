package com.microfinance.lending.dto;

import java.time.LocalDate;
import java.util.UUID;

public class NomineeResponse {
    private UUID nomineeId;
    private String name;
    private String relationship;
    private LocalDate dateOfBirth;
    private String contactNumber;

    // Getters and Setters
    public UUID getNomineeId() { return nomineeId; }
    public void setNomineeId(UUID nomineeId) { this.nomineeId = nomineeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}
