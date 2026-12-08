package com.microfinance.lending.controller;

import com.microfinance.lending.dto.OperatingExpenseRequest;
import com.microfinance.lending.dto.OperatingExpenseResponse;
import com.microfinance.lending.service.OperatingExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports/operating-expenses")

public class OperatingExpenseController {

    private final OperatingExpenseService operatingExpenseService;

    public OperatingExpenseController(OperatingExpenseService operatingExpenseService) {
        this.operatingExpenseService = operatingExpenseService;
    }

    @PostMapping("/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<OperatingExpenseResponse> recordExpense(
            @PathVariable UUID branchId,
            @Valid @RequestBody OperatingExpenseRequest request) {
        
        OperatingExpenseResponse response = operatingExpenseService.recordExpense(branchId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE')")
    public ResponseEntity<List<OperatingExpenseResponse>> getBranchExpenses(@PathVariable UUID branchId) {
        return ResponseEntity.ok(operatingExpenseService.getBranchExpenses(branchId));
    }
}

