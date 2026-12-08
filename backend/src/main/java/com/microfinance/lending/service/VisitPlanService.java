package com.microfinance.lending.service;

import com.microfinance.lending.dto.VisitPlanRequest;
import com.microfinance.lending.dto.VisitPlanResponse;

import java.util.List;
import java.util.UUID;

public interface VisitPlanService {
    VisitPlanResponse createVisitPlan(VisitPlanRequest request);
    VisitPlanResponse updateVisitPlanStatus(UUID planId, String status);
    List<VisitPlanResponse> getOfficerVisitPlans(UUID officerId);
    List<VisitPlanResponse> getAllVisitPlans(com.microfinance.lending.entity.User user);
}
