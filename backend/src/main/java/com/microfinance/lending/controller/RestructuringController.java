package com.microfinance.lending.controller;

import com.microfinance.lending.dto.RestructuringRequestDto;
import com.microfinance.lending.entity.RestructuringRequest;
import com.microfinance.lending.service.RestructuringService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restructuring")
public class RestructuringController {

    private final RestructuringService restructuringService;

    public RestructuringController(RestructuringService restructuringService) {
        this.restructuringService = restructuringService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RestructuringRequest> submitRequest(@Valid @RequestBody RestructuringRequestDto requestDto,
                                                              Authentication authentication) {
        return new ResponseEntity<>(restructuringService.submitRestructuringRequest(requestDto, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/{requestId}/approve")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RestructuringRequest> approveRequest(@PathVariable UUID requestId,
                                                               Authentication authentication) {
        return ResponseEntity.ok(restructuringService.approveRestructuring(requestId, authentication.getName()));
    }

    @PutMapping("/{requestId}/reject")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<RestructuringRequest> rejectRequest(@PathVariable UUID requestId,
                                                              Authentication authentication) {
        return ResponseEntity.ok(restructuringService.rejectRestructuring(requestId, authentication.getName()));
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<RestructuringRequest>> getLoanRequests(@PathVariable UUID loanId) {
        return ResponseEntity.ok(restructuringService.getLoanRestructuringRequests(loanId));
    }
}
