package com.microfinance.lending.controller;

import com.microfinance.lending.dto.RecoveryActionPlanRequest;
import com.microfinance.lending.entity.RecoveryActionPlan;
import com.microfinance.lending.service.RecoveryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recovery-plans")
public class RecoveryController {

    private final RecoveryService recoveryService;

    public RecoveryController(RecoveryService recoveryService) {
        this.recoveryService = recoveryService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RecoveryActionPlan> createPlan(@Valid @RequestBody RecoveryActionPlanRequest request,
                                                         Authentication authentication) {
        return new ResponseEntity<>(recoveryService.createActionPlan(request, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/{planId}/status")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RecoveryActionPlan> updateStatus(@PathVariable UUID planId,
                                                           @RequestParam String status,
                                                           Authentication authentication) {
        return ResponseEntity.ok(recoveryService.updateActionPlanStatus(planId, status, authentication.getName()));
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<RecoveryActionPlan>> getLoanPlans(@PathVariable UUID loanId) {
        return ResponseEntity.ok(recoveryService.getLoanRecoveryPlans(loanId));
    }

    @GetMapping("/officer/{officerId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<RecoveryActionPlan>> getOfficerPlans(@PathVariable UUID officerId) {
        return ResponseEntity.ok(recoveryService.getOfficerRecoveryPlans(officerId));
    }
}
