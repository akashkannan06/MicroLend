package com.microfinance.lending.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shg_capacity_building")
public class ShgCapacityBuilding {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "training_id", updatable = false, nullable = false)
    private UUID trainingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private JlgGroup group;

    @Column(name = "training_topic", nullable = false, length = 200)
    private String trainingTopic;

    @Column(name = "training_date", nullable = false)
    private LocalDate trainingDate;

    @Column(name = "attendees_count", nullable = false)
    private Integer attendeesCount;

    @Column(name = "is_skill_development", nullable = false)
    private Boolean isSkillDevelopment = false;

    @Column(name = "is_livelihood_activity", nullable = false)
    private Boolean isLivelihoodActivity = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public UUID getTrainingId() { return trainingId; }
    public void setTrainingId(UUID trainingId) { this.trainingId = trainingId; }
    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
