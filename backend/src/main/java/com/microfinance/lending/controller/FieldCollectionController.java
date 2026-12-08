package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.service.FieldCollectionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FieldCollectionController {

    private final FieldCollectionService fieldCollectionService;

    public FieldCollectionController(FieldCollectionService fieldCollectionService) {
        this.fieldCollectionService = fieldCollectionService;
    }

    @GetMapping("/collection/daily-sheet")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<CollectionPlanResponse>> getDailySheet(
            @RequestParam UUID officerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(fieldCollectionService.getDailyCollectionSheet(officerId, date));
    }

    @PostMapping("/collection/daily-sheet/generate")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<List<CollectionPlanResponse>> generateDailySheet(
            @RequestParam UUID officerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return new ResponseEntity<>(fieldCollectionService.generateDailyCollectionSheet(officerId, date), HttpStatus.CREATED);
    }

    @PostMapping("/field-visits")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<FieldVisitResponse> recordFieldVisit(
            @Valid @RequestBody FieldVisitRequest request,
            Authentication authentication) {
        return new ResponseEntity<>(fieldCollectionService.recordFieldVisit(request, authentication.getName()), HttpStatus.CREATED);
    }

    @PostMapping("/collection/record/{planId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordCollection(
            @PathVariable UUID planId,
            @Valid @RequestBody CollectionRecordRequest request,
            Authentication authentication) {
        fieldCollectionService.recordCollection(planId, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/collection/missed/{planId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Void> recordMissedCollection(
            @PathVariable UUID planId,
            @Valid @RequestBody MissedCollectionRequest request,
            Authentication authentication) {
        fieldCollectionService.recordMissedCollection(planId, request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reconciliation/submit")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<CashReconciliationResponse> submitCashReconciliation(
            @Valid @RequestBody CashSubmissionRequest request,
            Authentication authentication) {
        return new ResponseEntity<>(fieldCollectionService.submitCashReconciliation(request, authentication.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/reconciliation/{id}/verify")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<CashReconciliationResponse> verifyCashReconciliation(
            @PathVariable UUID id,
            Authentication authentication) {
        return ResponseEntity.ok(fieldCollectionService.verifyCashReconciliation(id, authentication.getName()));
    }

    @GetMapping("/collection/summary")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<CollectionSummaryResponse> getCollectionSummary(
            @RequestParam UUID officerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(fieldCollectionService.getCollectionSummary(officerId, date));
    }
}
