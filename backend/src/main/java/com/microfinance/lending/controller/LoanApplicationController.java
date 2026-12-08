package com.microfinance.lending.controller;

import com.microfinance.lending.dto.CreateApplicationRequest;
import com.microfinance.lending.dto.LoanApplicationResponse;
import com.microfinance.lending.enums.ApplicationStatus;
import com.microfinance.lending.dto.OfficerRecommendationRequest;
import com.microfinance.lending.dto.ReviewApplicationRequest;
import com.microfinance.lending.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-applications")
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    public LoanApplicationController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<LoanApplicationResponse> createApplication(@Valid @RequestBody CreateApplicationRequest request,
                                                                     Authentication authentication) {
        LoanApplicationResponse response = loanApplicationService.createApplication(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<LoanApplicationResponse> getApplication(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(loanApplicationService.getApplication(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<Page<LoanApplicationResponse>> searchApplications(@RequestParam(required = false) UUID branchId,
                                                                            @RequestParam(required = false) UUID borrowerId,
                                                                            @RequestParam(required = false) ApplicationStatus status,
                                                                            Pageable pageable) {
        return ResponseEntity.ok(loanApplicationService.searchApplications(branchId, borrowerId, status, pageable));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> submitApplication(@PathVariable("id") UUID id,
                                                  Authentication authentication) {
        loanApplicationService.submitApplication(id, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/recommend")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> addRecommendation(@PathVariable("id") UUID id,
                                                  @Valid @RequestBody OfficerRecommendationRequest request,
                                                  Authentication authentication) {
        loanApplicationService.addRecommendation(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'ADMIN')")
    public ResponseEntity<Void> reviewApplication(@PathVariable("id") UUID id,
                                                  @Valid @RequestBody ReviewApplicationRequest request,
                                                  Authentication authentication) {
        loanApplicationService.reviewApplication(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/e-sign")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN', 'BORROWER')")
    public ResponseEntity<Void> simulateESign(@PathVariable("id") UUID id,
                                              Authentication authentication) {
        loanApplicationService.simulateESign(id, authentication.getName());
        return ResponseEntity.ok().build();
    }
}
