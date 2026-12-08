package com.microfinance.lending.controller;

import com.microfinance.lending.dto.VisitPlanRequest;
import com.microfinance.lending.dto.VisitPlanResponse;
import com.microfinance.lending.service.VisitPlanService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/visit-plans")
public class VisitPlanController {

    private final VisitPlanService visitPlanService;

    public VisitPlanController(VisitPlanService visitPlanService) {
        this.visitPlanService = visitPlanService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<VisitPlanResponse> createVisitPlan(@RequestBody VisitPlanRequest request) {
        return ResponseEntity.ok(visitPlanService.createVisitPlan(request));
    }

    @PutMapping("/{planId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<VisitPlanResponse> updateVisitPlanStatus(@PathVariable UUID planId, @RequestParam String status) {
        return ResponseEntity.ok(visitPlanService.updateVisitPlanStatus(planId, status));
    }

    @GetMapping("/{officerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<VisitPlanResponse>> getOfficerVisitPlans(@PathVariable UUID officerId) {
        return ResponseEntity.ok(visitPlanService.getOfficerVisitPlans(officerId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<List<VisitPlanResponse>> getAllVisitPlans(org.springframework.security.core.Authentication authentication) {
        com.microfinance.lending.entity.User user = (com.microfinance.lending.entity.User) authentication.getPrincipal();
        return ResponseEntity.ok(visitPlanService.getAllVisitPlans(user));
    }
}
