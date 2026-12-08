package com.microfinance.lending.dto;

import com.microfinance.lending.enums.DayOfWeekEnum;
import com.microfinance.lending.enums.GraduationStatus;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.enums.GrtStatus;
import com.microfinance.lending.enums.MeetingFrequency;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class JlgResponse {
    private UUID groupId;
    private GroupType groupType;
    private String groupName;
    private UUID groupLeaderId;
    private String groupLeaderName;
    private UUID branchId;
    private UUID loanOfficerId;
    private String loanOfficerName;
    private LocalDate formationDate;
    private LocalDate grtDate;
    private GrtStatus grtStatus;
    private BigDecimal cohesionScore;
    private Boolean isActive;
    private DayOfWeekEnum meetingDay;
    private MeetingFrequency meetingFrequency;
    private GraduationStatus graduationStatus;
    private LocalDate graduationDate;

    // Getters and Setters
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public GroupType getGroupType() { return groupType; }
    public void setGroupType(GroupType groupType) { this.groupType = groupType; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public UUID getGroupLeaderId() { return groupLeaderId; }
    public void setGroupLeaderId(UUID groupLeaderId) { this.groupLeaderId = groupLeaderId; }
    public String getGroupLeaderName() { return groupLeaderName; }
    public void setGroupLeaderName(String groupLeaderName) { this.groupLeaderName = groupLeaderName; }
    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
    public UUID getLoanOfficerId() { return loanOfficerId; }
    public void setLoanOfficerId(UUID loanOfficerId) { this.loanOfficerId = loanOfficerId; }
    public String getLoanOfficerName() { return loanOfficerName; }
    public void setLoanOfficerName(String loanOfficerName) { this.loanOfficerName = loanOfficerName; }
    public LocalDate getFormationDate() { return formationDate; }
    public void setFormationDate(LocalDate formationDate) { this.formationDate = formationDate; }
    public LocalDate getGrtDate() { return grtDate; }
    public void setGrtDate(LocalDate grtDate) { this.grtDate = grtDate; }
    public GrtStatus getGrtStatus() { return grtStatus; }
    public void setGrtStatus(GrtStatus grtStatus) { this.grtStatus = grtStatus; }
    public BigDecimal getCohesionScore() { return cohesionScore; }
    public void setCohesionScore(BigDecimal cohesionScore) { this.cohesionScore = cohesionScore; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean active) { isActive = active; }
    public DayOfWeekEnum getMeetingDay() { return meetingDay; }
    public void setMeetingDay(DayOfWeekEnum meetingDay) { this.meetingDay = meetingDay; }
    public MeetingFrequency getMeetingFrequency() { return meetingFrequency; }
    public void setMeetingFrequency(MeetingFrequency meetingFrequency) { this.meetingFrequency = meetingFrequency; }
    public GraduationStatus getGraduationStatus() { return graduationStatus; }
    public void setGraduationStatus(GraduationStatus graduationStatus) { this.graduationStatus = graduationStatus; }
    public LocalDate getGraduationDate() { return graduationDate; }
    public void setGraduationDate(LocalDate graduationDate) { this.graduationDate = graduationDate; }
}
