package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.service.InsuranceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class InsuranceController {

    private final InsuranceService insuranceService;

    public InsuranceController(InsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @GetMapping("/loans/{id}/insurance")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<InsurancePolicyResponse> getPolicyByLoanId(@PathVariable UUID id) {
        return ResponseEntity.ok(insuranceService.getPolicyByLoanId(id));
    }

    @PostMapping("/insurance/claims")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<InsuranceClaimResponse> initiateClaim(
            @Valid @RequestBody ClaimInitiationRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                insuranceService.initiateClaim(request, authentication.getName())
        );
    }

    @PutMapping("/insurance/claims/{id}/status")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<InsuranceClaimResponse> updateClaimStatus(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimStatusUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(insuranceService.updateClaimStatus(id, request, authentication.getName()));
    }

    @PostMapping("/insurance/claims/{id}/settle")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<InsuranceClaimResponse> settleClaim(
            @PathVariable UUID id,
            @Valid @RequestBody ClaimSettlementRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(insuranceService.settleClaim(id, request, authentication.getName()));
    }

    @PostMapping("/insurance/shg-policies")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<ShgGroupInsuranceResponse> createShgGroupInsurance(
            @Valid @RequestBody ShgGroupInsuranceRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                insuranceService.createShgGroupInsurance(request, authentication.getName())
        );
    }

    @PostMapping("/insurance/policies/{id}/renew")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<InsurancePolicyResponse> renewPolicy(
            @PathVariable UUID id,
            @Valid @RequestBody InsuranceRenewalRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(insuranceService.renewPolicy(id, request, authentication.getName()));
    }

    @GetMapping("/insurance/reports/summary")
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<InsuranceSummaryReportResponse> getInsuranceSummaryReport() {
        return ResponseEntity.ok(insuranceService.getInsuranceSummaryReport());
    }

    @GetMapping("/insurance/policies")
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<InsurancePolicyResponse>> getAllPolicies() {
        return ResponseEntity.ok(insuranceService.getAllPolicies());
    }

    @GetMapping("/insurance/shg-policies")
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<ShgGroupInsuranceResponse>> getAllShgPolicies() {
        return ResponseEntity.ok(insuranceService.getAllShgPolicies());
    }

    @GetMapping("/insurance/claims")
    @PreAuthorize("hasAnyRole('COMPLIANCE', 'ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<InsuranceClaimResponse>> getAllClaims() {
        return ResponseEntity.ok(insuranceService.getAllClaims());
    }
}
