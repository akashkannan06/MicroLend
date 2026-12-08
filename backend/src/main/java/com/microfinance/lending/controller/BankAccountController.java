package com.microfinance.lending.controller;

import com.microfinance.lending.dto.BankAccountRequest;
import com.microfinance.lending.dto.BankAccountResponse;
import com.microfinance.lending.service.BankAccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bank-accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'BORROWER')")
    public ResponseEntity<BankAccountResponse> addBankAccount(@RequestBody BankAccountRequest request) {
        return ResponseEntity.ok(bankAccountService.addBankAccount(request));
    }

    @PostMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER')")
    public ResponseEntity<BankAccountResponse> verifyBankAccount(@PathVariable UUID id) {
        return ResponseEntity.ok(bankAccountService.verifyBankAccount(id));
    }

    @GetMapping("/borrower/{borrowerId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER', 'BRANCH_MANAGER', 'BORROWER')")
    public ResponseEntity<List<BankAccountResponse>> getBorrowerBankAccounts(@PathVariable UUID borrowerId) {
        return ResponseEntity.ok(bankAccountService.getBorrowerBankAccounts(borrowerId));
    }
}
