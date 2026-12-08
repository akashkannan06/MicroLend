package com.microfinance.lending.controller;

import com.microfinance.lending.dto.BorrowerRegistrationRequest;
import com.microfinance.lending.dto.BorrowerResponse;
import com.microfinance.lending.dto.CreditAssessmentResponse;
import com.microfinance.lending.dto.NomineeRequest;
import com.microfinance.lending.dto.NomineeResponse;
import com.microfinance.lending.service.BorrowerService;
import com.microfinance.lending.service.CreditBureauService;
import com.microfinance.lending.service.IndebtednessService;
import com.microfinance.lending.service.InsuranceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/borrowers")
public class BorrowerController {

    private final BorrowerService borrowerService;
    private final CreditBureauService creditBureauService;
    private final IndebtednessService indebtednessService;
    private final InsuranceService insuranceService;

    public BorrowerController(BorrowerService borrowerService,
                              CreditBureauService creditBureauService,
                              IndebtednessService indebtednessService,
                              InsuranceService insuranceService) {
        this.borrowerService = borrowerService;
        this.creditBureauService = creditBureauService;
        this.indebtednessService = indebtednessService;
        this.insuranceService = insuranceService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<BorrowerResponse> registerBorrower(@Valid @RequestBody BorrowerRegistrationRequest request) {
        BorrowerResponse response = borrowerService.registerBorrower(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<org.springframework.data.domain.Page<BorrowerResponse>> searchBorrowers(
            @RequestParam(required = false) String searchTerm,
            org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(borrowerService.searchBorrowers(searchTerm, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<BorrowerResponse> updateBorrower(
            @PathVariable UUID id,
            @Valid @RequestBody com.microfinance.lending.dto.BorrowerUpdateRequest request) {
        return ResponseEntity.ok(borrowerService.updateBorrower(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<BorrowerResponse> getBorrower(@PathVariable UUID id) {
        return ResponseEntity.ok(borrowerService.getBorrowerById(id));
    }

    @PostMapping("/{id}/credit-assessment")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<CreditAssessmentResponse> runCreditAssessment(@PathVariable UUID id) {
        return ResponseEntity.ok(creditBureauService.runCreditAssessment(id));
    }

    @GetMapping("/duplicate-check")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> checkDuplicate(
            @RequestParam(required = false) String aadhaar,
            @RequestParam(required = false) String mobile,
            @RequestParam(required = false) String pan) {
        
        borrowerService.checkDuplicate(aadhaar, mobile, pan);
        Map<String, String> response = new HashMap<>();
        response.put("status", "No duplicate found");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/eligibility")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> checkEligibility(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") BigDecimal requestedAmount) {
        
        boolean eligible = indebtednessService.isEligibleForLoan(id, requestedAmount);
        BigDecimal currentDebt = indebtednessService.getCurrentIndebtedness(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("borrowerId", id);
        response.put("currentIndebtedness", currentDebt);
        response.put("requestedAmount", requestedAmount);
        response.put("isEligible", eligible);
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/nominee")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<NomineeResponse> registerNominee(
            @PathVariable UUID id,
            @Valid @RequestBody NomineeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(insuranceService.registerNominee(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<?> deleteBorrower(@PathVariable UUID id, jakarta.servlet.http.HttpServletRequest request) {
        try {
            borrowerService.deleteBorrower(id);
            return ResponseEntity.noContent().build();
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            com.microfinance.lending.dto.ErrorResponse errorResponse = com.microfinance.lending.dto.ErrorResponse.builder()
                    .status(HttpStatus.CONFLICT.value())
                    .error(HttpStatus.CONFLICT.getReasonPhrase())
                    .message("Borrower cannot be deleted because financial or operational records are associated with this account.")
                    .path(request.getRequestURI())
                    .build();
            return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
        }
    }
}
