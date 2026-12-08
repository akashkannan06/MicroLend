package com.microfinance.lending.controller;

import com.microfinance.lending.dto.CreateLoanProductRequest;
import com.microfinance.lending.dto.LoanProductResponse;
import com.microfinance.lending.dto.UpdateLoanProductRequest;
import com.microfinance.lending.service.LoanProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-products")
public class LoanProductController {

    private final LoanProductService loanProductService;

    public LoanProductController(LoanProductService loanProductService) {
        this.loanProductService = loanProductService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<LoanProductResponse> createProduct(@Valid @RequestBody CreateLoanProductRequest request) {
        return new ResponseEntity<>(loanProductService.createProduct(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<LoanProductResponse> updateProduct(
            @PathVariable UUID id, 
            @Valid @RequestBody UpdateLoanProductRequest request) {
        return ResponseEntity.ok(loanProductService.updateProduct(id, request));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<LoanProductResponse> activateProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(loanProductService.activateProduct(id));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<LoanProductResponse> deactivateProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(loanProductService.deactivateProduct(id));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'CREDIT_COMMITTEE')")
    public ResponseEntity<LoanProductResponse> getProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(loanProductService.getProduct(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'CREDIT_COMMITTEE')")
    public ResponseEntity<Page<LoanProductResponse>> listProducts(
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String productCode,
            @RequestParam(required = false) String productName,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(loanProductService.listProducts(isActive, productCode, productName, pageable));
    }
}
