package com.microfinance.lending.entity;

import com.microfinance.lending.enums.DayOfWeekEnum;
import com.microfinance.lending.enums.GraduationStatus;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.enums.GrtStatus;
import com.microfinance.lending.enums.MeetingFrequency;
import com.microfinance.lending.enums.ShgGrade;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_groups")
public class JlgGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "group_id", updatable = false, nullable = false)
    private UUID groupId;

    @Enumerated(EnumType.STRING)
    @Column(name = "group_type", nullable = false, length = 20)
    private GroupType groupType;

    @Column(name = "group_name", nullable = false, length = 100)
    private String groupName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_leader_id")
    private Borrower groupLeader;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_officer_id", nullable = false)
    private User loanOfficer;

    @Column(name = "formation_date", nullable = false)
    private LocalDate formationDate;

    @Column(name = "grt_date")
    private LocalDate grtDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "grt_status", length = 20)
    private GrtStatus grtStatus;

    @Column(name = "cohesion_score", precision = 4, scale = 2)
    private BigDecimal cohesionScore;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "meeting_day", length = 15)
    private DayOfWeekEnum meetingDay;

    @Enumerated(EnumType.STRING)
    @Column(name = "meeting_frequency", length = 20)
    private MeetingFrequency meetingFrequency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vo_id")
    private VillageOrganisation vo;

    @Enumerated(EnumType.STRING)
    @Column(name = "shg_grade", length = 20)
    private ShgGrade shgGrade;

    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;

    @Column(name = "ifsc_code", length = 20)
    private String ifscCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "graduation_status", length = 20)
    private GraduationStatus graduationStatus;

    @Column(name = "graduation_date")
    private LocalDate graduationDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public JlgGroup() {}

    public UUID getGroupId() { return groupId; }
    public void setGroupId(UUID groupId) { this.groupId = groupId; }
    public GroupType getGroupType() { return groupType; }
    public void setGroupType(GroupType groupType) { this.groupType = groupType; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public Borrower getGroupLeader() { return groupLeader; }
    public void setGroupLeader(Borrower groupLeader) { this.groupLeader = groupLeader; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public User getLoanOfficer() { return loanOfficer; }
    public void setLoanOfficer(User loanOfficer) { this.loanOfficer = loanOfficer; }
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
    public VillageOrganisation getVo() { return vo; }
    public void setVo(VillageOrganisation vo) { this.vo = vo; }
    public ShgGrade getShgGrade() { return shgGrade; }
    public void setShgGrade(ShgGrade shgGrade) { this.shgGrade = shgGrade; }
    public String getBankAccountNumber() { return bankAccountNumber; }
    public void setBankAccountNumber(String bankAccountNumber) { this.bankAccountNumber = bankAccountNumber; }
    public String getIfscCode() { return ifscCode; }
    public void setIfscCode(String ifscCode) { this.ifscCode = ifscCode; }
    public GraduationStatus getGraduationStatus() { return graduationStatus; }
    public void setGraduationStatus(GraduationStatus graduationStatus) { this.graduationStatus = graduationStatus; }
    public LocalDate getGraduationDate() { return graduationDate; }
    public void setGraduationDate(LocalDate graduationDate) { this.graduationDate = graduationDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
