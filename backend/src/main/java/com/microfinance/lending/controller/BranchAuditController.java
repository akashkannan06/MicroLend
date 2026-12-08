package com.microfinance.lending.controller;

import com.microfinance.lending.dto.BranchAuditRequest;
import com.microfinance.lending.dto.BranchAuditResponse;
import com.microfinance.lending.service.BranchAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audits")
public class BranchAuditController {

    private final BranchAuditService branchAuditService;

    public BranchAuditController(BranchAuditService branchAuditService) {
        this.branchAuditService = branchAuditService;
    }

    @PostMapping("/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<BranchAuditResponse> createAudit(@PathVariable UUID branchId, 
                                                           @RequestParam UUID auditorId, 
                                                           @RequestBody BranchAuditRequest request) {
        return ResponseEntity.ok(branchAuditService.createAudit(branchId, auditorId, request));
    }

    @GetMapping("/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<List<BranchAuditResponse>> getBranchAudits(@PathVariable UUID branchId) {
        return ResponseEntity.ok(branchAuditService.getBranchAudits(branchId));
    }
}
