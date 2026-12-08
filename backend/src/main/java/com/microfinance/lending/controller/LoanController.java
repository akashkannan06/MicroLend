package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<LoanResponse> createLoan(@Valid @RequestBody CreateLoanRequest request,
                                                   Authentication authentication) {
        LoanResponse response = loanService.createLoan(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<LoanResponse> getLoan(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(loanService.getLoan(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN')")
    public ResponseEntity<Page<LoanResponse>> searchLoans(@RequestParam(required = false) UUID branchId,
                                                          @RequestParam(required = false) UUID borrowerId,
                                                          @RequestParam(required = false) LoanStatus status,
                                                          Pageable pageable) {
        return ResponseEntity.ok(loanService.searchLoans(branchId, borrowerId, status, pageable));
    }

    @GetMapping("/{id}/emi-schedule")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<List<EmiScheduleResponse>> getEmiSchedule(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(loanService.getEmiSchedule(id));
    }

    @PostMapping("/{id}/repayments")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RepaymentResponse> recordRepayment(@PathVariable("id") UUID id,
                                                             @Valid @RequestBody RepaymentRequest request,
                                                             Authentication authentication) {
        return new ResponseEntity<>(loanService.recordRepayment(id, request, authentication.getName()), HttpStatus.CREATED);
    }

    @GetMapping("/{id}/repayments")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<Page<RepaymentResponse>> getRepaymentHistory(@PathVariable("id") UUID id,
                                                                       Pageable pageable) {
        return ResponseEntity.ok(loanService.getRepaymentHistory(id, pageable));
    }

    @GetMapping("/{id}/outstanding")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<OutstandingResponse> getOutstanding(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(loanService.getOutstanding(id));
    }

    @PostMapping("/{id}/prepay")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> prepay(@PathVariable("id") UUID id,
                                       @Valid @RequestBody PrepaymentRequest request,
                                       Authentication authentication) {
        loanService.prepay(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/foreclose")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> foreclose(@PathVariable("id") UUID id,
                                          @Valid @RequestBody ForeclosureRequest request,
                                          Authentication authentication) {
        loanService.foreclose(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/interest-waiver")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> requestInterestWaiver(@PathVariable("id") UUID id,
                                                      @Valid @RequestBody InterestWaiverRequest request,
                                                      Authentication authentication) {
        loanService.requestInterestWaiver(id, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/interest-waiver/approve")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> approveInterestWaiver(@PathVariable("id") UUID id,
                                                      Authentication authentication) {
        loanService.approveInterestWaiver(id, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/repayments/export/pdf")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<byte[]> exportRepaymentsPdf(@PathVariable("id") UUID id) {
        byte[] pdfBytes = loanService.exportRepaymentHistoryPdf(id);
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "repayment_history_" + id + ".pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/{id}/repayments/export/excel")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'CREDIT_COMMITTEE', 'COMPLIANCE', 'ADMIN', 'BORROWER')")
    public ResponseEntity<byte[]> exportRepaymentsExcel(@PathVariable("id") UUID id) {
        byte[] excelBytes = loanService.exportRepaymentHistoryExcel(id);
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDispositionFormData("attachment", "repayment_history_" + id + ".xlsx");
        return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
    }

    @PostMapping(value = "/repayments/bulk", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<BulkRepaymentResult> uploadBulkRepayments(@RequestParam("file") org.springframework.web.multipart.MultipartFile file,
                                                                   Authentication authentication) throws Exception {
        BulkRepaymentResult result = loanService.uploadBulkRepayments(file.getBytes(), authentication.getName());
        return ResponseEntity.ok(result);
    }
}
