package com.microfinance.lending.dto;

import java.time.LocalDate;
import java.util.UUID;

public class ShgCapacityBuildingRequest {
    private UUID groupId;
    private String trainingTopic;
    private LocalDate trainingDate;
    private Integer attendeesCount;
    private Boolean isSkillDevelopment = false;
    private Boolean isLivelihoodActivity = false;

    // Getters and Setters
    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public String getTrainingTopic() { return trainingTopic; }
    public void setTrainingTopic(String trainingTopic) { this.trainingTopic = trainingTopic; }
    public LocalDate getTrainingDate() { return trainingDate; }
    public void setTrainingDate(LocalDate trainingDate) { this.trainingDate = trainingDate; }
    public Integer getAttendeesCount() { return attendeesCount; }
    public void setAttendeesCount(Integer attendeesCount) { this.attendeesCount = attendeesCount; }
    public Boolean getIsSkillDevelopment() { return isSkillDevelopment; }
    public void setIsSkillDevelopment(Boolean isSkillDevelopment) { this.isSkillDevelopment = isSkillDevelopment; }
    public Boolean getIsLivelihoodActivity() { return isLivelihoodActivity; }
    public void setIsLivelihoodActivity(Boolean isLivelihoodActivity) { this.isLivelihoodActivity = isLivelihoodActivity; }
}
