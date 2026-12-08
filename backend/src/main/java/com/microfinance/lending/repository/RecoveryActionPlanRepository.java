package com.microfinance.lending.repository;

import com.microfinance.lending.entity.RecoveryActionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RecoveryActionPlanRepository extends JpaRepository<RecoveryActionPlan, UUID> {
    List<RecoveryActionPlan> findByLoan_LoanIdOrderByActionPlanDateDesc(UUID loanId);
    List<RecoveryActionPlan> findByAssignedOfficer_Id(UUID officerId);
}
