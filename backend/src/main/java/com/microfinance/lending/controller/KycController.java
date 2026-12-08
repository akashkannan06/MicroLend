package com.microfinance.lending.controller;

import com.microfinance.lending.dto.KycVerificationRequest;
import com.microfinance.lending.enums.KycStatus;
import com.microfinance.lending.service.KycService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/kyc")
public class KycController {

    private final KycService kycService;

    public KycController(KycService kycService) {
        this.kycService = kycService;
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> verifyKyc(@Valid @RequestBody KycVerificationRequest request) {
        KycStatus status = kycService.verifyKyc(request.getBorrowerId(), request.getOtp());
        Map<String, String> response = new HashMap<>();
        response.put("status", status.name());
        response.put("message", "KYC Verification " + status.name());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{borrowerId}/status")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'ADMIN', 'CREDIT_COMMITTEE')")
    public ResponseEntity<Map<String, String>> getKycStatus(@PathVariable UUID borrowerId) {
        KycStatus status = kycService.getKycStatus(borrowerId);
        Map<String, String> response = new HashMap<>();
        response.put("borrowerId", borrowerId.toString());
        response.put("kycStatus", status.name());
        return ResponseEntity.ok(response);
    }
}
