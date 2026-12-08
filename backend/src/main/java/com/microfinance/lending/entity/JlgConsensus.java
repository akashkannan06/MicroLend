package com.microfinance.lending.entity;

import com.microfinance.lending.enums.ConsensusResult;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "group_consensus")
public class JlgConsensus {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "consensus_id", updatable = false, nullable = false)
    private UUID consensusId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private JlgGroup group;

    @Column(name = "decision", nullable = false)
    private String decision;

    @Column(name = "decision_date", nullable = false)
    private LocalDate decisionDate;

    // Could be stored as JSON String array of Borrower UUIDs
    @Column(name = "participating_members", columnDefinition = "TEXT")
    private String participatingMembers;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, length = 20)
    private ConsensusResult result;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public JlgConsensus() {}

    public UUID getConsensusId() { return consensusId; }
    public void setConsensusId(UUID consensusId) { this.consensusId = consensusId; }
    public JlgGroup getGroup() { return group; }
    public void setGroup(JlgGroup group) { this.group = group; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public LocalDate getDecisionDate() { return decisionDate; }
    public void setDecisionDate(LocalDate decisionDate) { this.decisionDate = decisionDate; }
    public String getParticipatingMembers() { return participatingMembers; }
    public void setParticipatingMembers(String participatingMembers) { this.participatingMembers = participatingMembers; }
    public ConsensusResult getResult() { return result; }
    public void setResult(ConsensusResult result) { this.result = result; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
