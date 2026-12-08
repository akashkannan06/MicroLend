package com.microfinance.lending.service;

import com.microfinance.lending.dto.RecoveryActionPlanRequest;
import com.microfinance.lending.entity.RecoveryActionPlan;

import java.util.List;
import java.util.UUID;

public interface RecoveryService {
    RecoveryActionPlan createActionPlan(RecoveryActionPlanRequest request, String username);
    RecoveryActionPlan updateActionPlanStatus(UUID planId, String status, String username);
    List<RecoveryActionPlan> getLoanRecoveryPlans(UUID loanId);
    List<RecoveryActionPlan> getOfficerRecoveryPlans(UUID officerId);
}
