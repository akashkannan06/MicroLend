package com.microfinance.lending.repository;

import com.microfinance.lending.entity.VisitPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface VisitPlanRepository extends JpaRepository<VisitPlan, UUID> {
    List<VisitPlan> findByOfficer_Id(UUID officerId);
    List<VisitPlan> findByOfficer_Branch_Id(UUID branchId);
    List<VisitPlan> findByOfficer_IdAndPlannedDateBetween(UUID officerId, LocalDate startDate, LocalDate endDate);
}
