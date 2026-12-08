package com.microfinance.lending.controller;

import com.microfinance.lending.dto.DisbursementRequest;
import com.microfinance.lending.dto.DisbursementResponse;
import com.microfinance.lending.service.DisbursementService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/disbursements")
public class DisbursementController {

    private final DisbursementService disbursementService;

    public DisbursementController(DisbursementService disbursementService) {
        this.disbursementService = disbursementService;
    }

    @PostMapping
    @PreAuthorize("hasRole('LOAN_OFFICER')")
    public ResponseEntity<DisbursementResponse> initiateDisbursement(@RequestBody DisbursementRequest request) {
        return ResponseEntity.ok(disbursementService.initiateDisbursement(request));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<DisbursementResponse> approveCashDisbursement(@PathVariable UUID id, @RequestBody Map<String, UUID> body) {
        UUID approverId = body.get("approvedBy");
        return ResponseEntity.ok(disbursementService.approveCashDisbursement(id, approverId));
    }

    @PostMapping("/{id}/reinitiate")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<DisbursementResponse> reinitiateDisbursement(@PathVariable UUID id, @RequestBody Map<String, UUID> body) {
        UUID initiatorId = body.get("initiatedBy");
        return ResponseEntity.ok(disbursementService.reinitiateDisbursement(id, initiatorId));
    }

    @PostMapping("/bulk-neft")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Resource> generateBulkNeftBatch(@RequestBody Map<String, UUID> body) {
        UUID branchId = body.get("branchId");
        UUID generatedBy = body.get("generatedBy");
        
        Resource resource = disbursementService.generateBulkNeftBatch(branchId, generatedBy);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"neft_batch.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(resource);
    }

    @GetMapping("/pending-approval")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<DisbursementResponse>> getPendingCashApprovals() {
        return ResponseEntity.ok(disbursementService.getPendingCashApprovals());
    }
}
