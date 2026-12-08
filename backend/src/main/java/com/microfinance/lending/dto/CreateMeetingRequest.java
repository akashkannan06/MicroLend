package com.microfinance.lending.dto;

import com.microfinance.lending.enums.MeetingType;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class CreateMeetingRequest {
    @NotNull(message = "Meeting date is required")
    private LocalDate meetingDate;

    @NotNull(message = "Meeting type is required")
    private MeetingType meetingType;

    private String location;

    private UUID facilitatorId;

    public LocalDate getMeetingDate() { return meetingDate; }
    public void setMeetingDate(LocalDate meetingDate) { this.meetingDate = meetingDate; }
    public MeetingType getMeetingType() { return meetingType; }
    public void setMeetingType(MeetingType meetingType) { this.meetingType = meetingType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public UUID getFacilitatorId() { return facilitatorId; }
    public void setFacilitatorId(UUID facilitatorId) { this.facilitatorId = facilitatorId; }
}
