package com.microfinance.lending.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "village_organisations")
public class VillageOrganisation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "vo_id", updatable = false, nullable = false)
    private UUID voId;

    @Column(name = "vo_name", nullable = false, length = 100)
    private String voName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @OneToMany(mappedBy = "vo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<JlgGroup> shgs;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public UUID getVoId() { return voId; }
    public void setVoId(UUID voId) { this.voId = voId; }
    public String getVoName() { return voName; }
    public void setVoName(String voName) { this.voName = voName; }
    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }
    public List<JlgGroup> getShgs() { return shgs; }
    public void setShgs(List<JlgGroup> shgs) { this.shgs = shgs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
