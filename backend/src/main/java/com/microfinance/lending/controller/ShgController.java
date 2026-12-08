package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ShgGrade;
import com.microfinance.lending.service.ShgManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shg")
public class ShgController {

    @Autowired
    private ShgManagementService shgService;

    @PutMapping("/{id}/bank-linkage")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<JlgGroup> linkBankAccount(@PathVariable UUID id, @RequestParam String bankAccountNumber, @RequestParam String ifscCode) {
        return ResponseEntity.ok(shgService.linkBankAccount(id, bankAccountNumber, ifscCode));
    }

    @PostMapping("/savings")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<ShgSavings> recordSavings(@RequestBody ShgSavingsRequest request, Principal principal) {
        return ResponseEntity.ok(shgService.recordSavings(request, principal.getName()));
    }

    @GetMapping("/savings/{borrowerId}/passbook")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'BORROWER')")
    public ResponseEntity<List<ShgSavingsPassbookResponse>> getPassbook(@PathVariable UUID borrowerId) {
        return ResponseEntity.ok(shgService.getPassbook(borrowerId));
    }

    @GetMapping("/{id}/corpus")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<BigDecimal> calculateCorpus(@PathVariable UUID id) {
        return ResponseEntity.ok(shgService.calculateCorpus(id));
    }

    @PostMapping("/internal-loans")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<ShgInternalLoan> issueInternalLoan(@RequestBody ShgInternalLoanRequest request) {
        return ResponseEntity.ok(shgService.issueInternalLoan(request));
    }

    @PostMapping("/internal-loans/{id}/repayment")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<ShgInternalLoan> recordInternalLoanRepayment(@PathVariable UUID id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(shgService.recordInternalLoanRepayment(id, amount));
    }

    @PostMapping("/meetings")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<ShgMeeting> recordMeeting(@RequestBody ShgMeetingRequest request) {
        return ResponseEntity.ok(shgService.recordMeeting(request));
    }

    @PostMapping("/{id}/grading")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ShgGrade> gradeShg(@PathVariable UUID id) {
        return ResponseEntity.ok(shgService.gradeShg(id));
    }

    @PostMapping("/{id}/profit-distribution")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<ShgProfitDistribution> distributeProfit(@PathVariable UUID id, @RequestParam int year) {
        return ResponseEntity.ok(shgService.distributeProfit(id, year));
    }

    @PostMapping("/capacity-building")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<ShgCapacityBuilding> recordCapacityBuilding(@RequestBody ShgCapacityBuildingRequest request) {
        return ResponseEntity.ok(shgService.recordCapacityBuilding(request));
    }
}
