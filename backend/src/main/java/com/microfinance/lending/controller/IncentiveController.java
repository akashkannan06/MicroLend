package com.microfinance.lending.controller;

import com.microfinance.lending.dto.IncentiveSlabRequest;
import com.microfinance.lending.dto.IncentiveSlabResponse;
import com.microfinance.lending.dto.OfficerIncentiveResponse;
import com.microfinance.lending.service.IncentiveService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/incentives")
public class IncentiveController {

    private final IncentiveService incentiveService;

    public IncentiveController(IncentiveService incentiveService) {
        this.incentiveService = incentiveService;
    }

    @PostMapping("/slabs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IncentiveSlabResponse> createSlab(@RequestBody IncentiveSlabRequest request) {
        return ResponseEntity.ok(incentiveService.createSlab(request));
    }

    @GetMapping("/slabs")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<List<IncentiveSlabResponse>> getAllSlabs() {
        return ResponseEntity.ok(incentiveService.getAllSlabs());
    }

    @PostMapping("/calculate")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<List<OfficerIncentiveResponse>> calculateIncentives(@RequestParam Integer month, @RequestParam Integer year) {
        return ResponseEntity.ok(incentiveService.calculateIncentives(month, year));
    }

    @GetMapping("/{officerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<OfficerIncentiveResponse>> getOfficerIncentives(@PathVariable UUID officerId) {
        return ResponseEntity.ok(incentiveService.getOfficerIncentives(officerId));
    }
}
