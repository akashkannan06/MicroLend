package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ShgMeetingRequest {
    private UUID groupId;
    private LocalDate meetingDate;
    private Integer attendanceCount;
    private String agenda;
    private String discussionMinutes;
    private BigDecimal savingsCollected;

    // Getters and Setters
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public LocalDate getMeetingDate() { return meetingDate; }
    public void setMeetingDate(LocalDate meetingDate) { this.meetingDate = meetingDate; }
    public Integer getAttendanceCount() { return attendanceCount; }
    public void setAttendanceCount(Integer attendanceCount) { this.attendanceCount = attendanceCount; }
    public String getAgenda() { return agenda; }
    public void setAgenda(String agenda) { this.agenda = agenda; }
    public String getDiscussionMinutes() { return discussionMinutes; }
    public void setDiscussionMinutes(String discussionMinutes) { this.discussionMinutes = discussionMinutes; }
    public BigDecimal getSavingsCollected() { return savingsCollected; }
    public void setSavingsCollected(BigDecimal savingsCollected) { this.savingsCollected = savingsCollected; }
}
