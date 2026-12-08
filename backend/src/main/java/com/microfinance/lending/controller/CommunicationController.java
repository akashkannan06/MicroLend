package com.microfinance.lending.controller;

import com.microfinance.lending.dto.AuditLogResponse;
import com.microfinance.lending.dto.SmsRequest;
import com.microfinance.lending.provider.NotificationProvider;
import com.microfinance.lending.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/communication")
public class CommunicationController {

    private final NotificationProvider notificationProvider;
    private final AuditService auditService;

    public CommunicationController(NotificationProvider notificationProvider, AuditService auditService) {
        this.notificationProvider = notificationProvider;
        this.auditService = auditService;
    }

    @PostMapping("/sms")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<Map<String, String>> sendSms(@Valid @RequestBody SmsRequest request, Authentication authentication) {
        notificationProvider.sendSms(request.getMobileNumber(), request.getMessage());
        
        UUID userId = null;
        if (authentication.getPrincipal() instanceof com.microfinance.lending.entity.User) {
            userId = ((com.microfinance.lending.entity.User) authentication.getPrincipal()).getId();
        }
        
        auditService.logAction("COMMUNICATION", "SMS", "SEND_SMS", userId, null, "Sent SMS to " + request.getMobileNumber());
        
        return ResponseEntity.ok(Map.of("message", "SMS sent successfully"));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE')")
    public ResponseEntity<List<AuditLogResponse>> getRecentLogs(@RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(auditService.getRecentLogs(limit));
    }
}
