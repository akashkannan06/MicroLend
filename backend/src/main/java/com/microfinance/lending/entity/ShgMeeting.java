package com.microfinance.lending.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "shg_meetings")
public class ShgMeeting {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "meeting_id", updatable = false, nullable = false)
    private UUID meetingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private JlgGroup group;

    @Column(name = "meeting_date", nullable = false)
    private LocalDate meetingDate;

    @Column(name = "attendance_count", nullable = false)
    private Integer attendanceCount;

    @Column(name = "agenda")
    private String agenda;

    @Column(name = "discussion_minutes")
    private String discussionMinutes;

    @Column(name = "savings_collected")
    private BigDecimal savingsCollected;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public UUID getMeetingId() { return meetingId; }
    public void setMeetingId(UUID meetingId) { this.meetingId = meetingId; }
    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
