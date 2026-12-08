package com.microfinance.lending.dto;

import com.microfinance.lending.enums.DayOfWeekEnum;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.enums.MeetingFrequency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class CreateJlgRequest {

    @NotNull(message = "Group type is required")
    private GroupType groupType;

    @NotBlank(message = "Group name is required")
    private String groupName;

    @NotNull(message = "Branch ID is required")
    private UUID branchId;

    private DayOfWeekEnum meetingDay;

    private MeetingFrequency meetingFrequency;

    public GroupType getGroupType() { return groupType; }
    public void setGroupType(GroupType groupType) { this.groupType = groupType; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }
    public DayOfWeekEnum getMeetingDay() { return meetingDay; }
    public void setMeetingDay(DayOfWeekEnum meetingDay) { this.meetingDay = meetingDay; }
    public MeetingFrequency getMeetingFrequency() { return meetingFrequency; }
    public void setMeetingFrequency(MeetingFrequency meetingFrequency) { this.meetingFrequency = meetingFrequency; }
}
