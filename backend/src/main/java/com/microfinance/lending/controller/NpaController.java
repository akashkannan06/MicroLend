package com.microfinance.lending.controller;

import com.microfinance.lending.dto.WriteOffSubmissionRequest;
import com.microfinance.lending.dto.WriteOffRecoveryRequest;
import com.microfinance.lending.enums.NpaClassification;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.LegalNotice;
import com.microfinance.lending.entity.WriteOffRequest;
import com.microfinance.lending.entity.WriteOffRecovery;
import com.microfinance.lending.service.NpaManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/npa")
public class NpaController {

    private final NpaManagementService npaManagementService;

    public NpaController(NpaManagementService npaManagementService) {
        this.npaManagementService = npaManagementService;
    }

    @GetMapping("/legal-notices")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN', 'CREDIT_COMMITTEE')")
    public ResponseEntity<List<LegalNotice>> getAllLegalNotices() {
        return ResponseEntity.ok(npaManagementService.getAllLegalNotices());
    }

    @PostMapping("/loan/{loanId}/legal-notice")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<LegalNotice> generateLegalNotice(@PathVariable UUID loanId, Authentication authentication) {
        return new ResponseEntity<>(npaManagementService.generateLegalNotice(loanId, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/legal-notice/{noticeId}/approve")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<LegalNotice> approveLegalNotice(@PathVariable UUID noticeId, Authentication authentication) {
        return ResponseEntity.ok(npaManagementService.approveLegalNotice(noticeId, authentication.getName()));
    }

    @PutMapping("/legal-notice/{noticeId}/reject")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<LegalNotice> rejectLegalNotice(@PathVariable UUID noticeId, Authentication authentication) {
        return ResponseEntity.ok(npaManagementService.rejectLegalNotice(noticeId, authentication.getName()));
    }

    @PostMapping("/write-off")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<WriteOffRequest> submitWriteOffRequest(
            @Valid @RequestBody WriteOffSubmissionRequest request,
            Authentication authentication) {
        return new ResponseEntity<>(npaManagementService.submitWriteOffRequest(request, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/write-off/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN')") // Usually only Admins or Credit Committee can approve write-offs
    public ResponseEntity<WriteOffRequest> approveWriteOff(
            @PathVariable UUID id,
            Authentication authentication) {
        return ResponseEntity.ok(npaManagementService.approveWriteOff(id, authentication.getName()));
    }

    @PutMapping("/write-off/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<WriteOffRequest> rejectWriteOff(
            @PathVariable UUID id,
            Authentication authentication) {
        return ResponseEntity.ok(npaManagementService.rejectWriteOff(id, authentication.getName()));
    }

    @PostMapping("/write-off/{loanId}/recover")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<WriteOffRecovery> recordWriteOffRecovery(@PathVariable UUID loanId,
                                                                   @Valid @RequestBody WriteOffRecoveryRequest request,
                                                                   Authentication authentication) {
        request.setLoanId(loanId);
        return new ResponseEntity<>(npaManagementService.recordWriteOffRecovery(request, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/loans/{id}/npa-classify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Loan> classifyNpa(@PathVariable UUID id,
                                            @RequestParam NpaClassification classification,
                                            Authentication authentication) {
        return ResponseEntity.ok(npaManagementService.manualNpaClassify(id, classification, authentication.getName()));
    }
}
