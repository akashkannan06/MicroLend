package com.microfinance.lending.controller;

import com.microfinance.lending.dto.DelinquencyResponse;
import com.microfinance.lending.dto.ParMetricsResponse;
import com.microfinance.lending.dto.TrendReportResponse;
import com.microfinance.lending.entity.EwsScore;
import com.microfinance.lending.service.DelinquencyService;
import com.microfinance.lending.service.EwsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class DelinquencyController {

    private final DelinquencyService delinquencyService;
    private final EwsService ewsService;

    public DelinquencyController(DelinquencyService delinquencyService, EwsService ewsService) {
        this.delinquencyService = delinquencyService;
        this.ewsService = ewsService;
    }

    @GetMapping("/delinquency/loan/{loanId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN', 'CREDIT_COMMITTEE', 'COMPLIANCE')")
    public ResponseEntity<DelinquencyResponse> getLoanDelinquency(@PathVariable UUID loanId) {
        return ResponseEntity.ok(delinquencyService.calculateDpdForLoan(loanId));
    }

    @PostMapping("/loan/{loanId}/recalculate")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<DelinquencyResponse> recalculateDelinquency(@PathVariable UUID loanId) {
        return ResponseEntity.ok(delinquencyService.calculateDpdForLoan(loanId));
    }

    @GetMapping(value = {"/par/{branchId}", "/par"})
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN', 'CREDIT_COMMITTEE', 'COMPLIANCE')")
    public ResponseEntity<ParMetricsResponse> getBranchParMetrics(@PathVariable(required = false) UUID branchId) {
        return ResponseEntity.ok(delinquencyService.calculateParMetrics(branchId));
    }

    @GetMapping("/delinquency/reports/trends")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN', 'COMPLIANCE')")
    public ResponseEntity<TrendReportResponse> getDelinquencyTrendReport(
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) UUID officerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(delinquencyService.getDelinquencyTrendReport(branchId, productId, officerId, startDate, endDate));
    }

    @GetMapping("/delinquency/ews/{loanId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<EwsScore> getEwsScore(@PathVariable UUID loanId) {
        return ResponseEntity.ok(ewsService.getEwsScore(loanId));
    }
}
