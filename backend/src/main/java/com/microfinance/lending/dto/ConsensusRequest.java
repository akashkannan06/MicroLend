package com.microfinance.lending.dto;

import com.microfinance.lending.enums.ConsensusResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class ConsensusRequest {
    @NotBlank(message = "Decision description is required")
    private String decision;

    @NotNull(message = "Decision date is required")
    private LocalDate decisionDate;

    @NotNull(message = "Result is required")
    private ConsensusResult result;

    private List<UUID> participatingMembers;
    
    private String remarks;

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public LocalDate getDecisionDate() { return decisionDate; }
    public void setDecisionDate(LocalDate decisionDate) { this.decisionDate = decisionDate; }
    public ConsensusResult getResult() { return result; }
    public void setResult(ConsensusResult result) { this.result = result; }
    public List<UUID> getParticipatingMembers() { return participatingMembers; }
    public void setParticipatingMembers(List<UUID> participatingMembers) { this.participatingMembers = participatingMembers; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
