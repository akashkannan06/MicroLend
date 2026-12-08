package com.microfinance.lending.controller;

import com.microfinance.lending.dto.NachMandateRequest;
import com.microfinance.lending.dto.NachMandateResponse;
import com.microfinance.lending.dto.PaymentLinkRequest;
import com.microfinance.lending.dto.PaymentLinkResponse;
import com.microfinance.lending.service.PaymentCollectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentCollectionController {

    private final PaymentCollectionService paymentCollectionService;

    public PaymentCollectionController(PaymentCollectionService paymentCollectionService) {
        this.paymentCollectionService = paymentCollectionService;
    }

    @PostMapping("/upi-link")
    @PreAuthorize("hasRole('LOAN_OFFICER')")
    public ResponseEntity<PaymentLinkResponse> generateUpiPaymentLink(@RequestBody PaymentLinkRequest request) {
        return ResponseEntity.ok(paymentCollectionService.generateUpiPaymentLink(request));
    }

    @PostMapping("/upi-link/{linkId}/simulate-payment")
    public ResponseEntity<PaymentLinkResponse> simulateUpiPaymentSuccess(@PathVariable UUID linkId) {
        return ResponseEntity.ok(paymentCollectionService.simulateUpiPaymentSuccess(linkId));
    }

    @PostMapping("/nach-mandates")
    @PreAuthorize("hasRole('LOAN_OFFICER')")
    public ResponseEntity<NachMandateResponse> registerNachMandate(@RequestBody NachMandateRequest request) {
        return ResponseEntity.ok(paymentCollectionService.registerNachMandate(request));
    }

    @PostMapping("/nach-mandates/{mandateId}/simulate-debit")
    public ResponseEntity<NachMandateResponse> simulateNachDebit(@PathVariable UUID mandateId) {
        return ResponseEntity.ok(paymentCollectionService.simulateNachDebit(mandateId));
    }
}
