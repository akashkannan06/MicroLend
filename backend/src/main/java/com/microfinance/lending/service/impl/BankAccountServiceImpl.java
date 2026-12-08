package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.BankAccountRequest;
import com.microfinance.lending.dto.BankAccountResponse;
import com.microfinance.lending.entity.BankAccount;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.provider.PennyDropProvider;
import com.microfinance.lending.repository.BankAccountRepository;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.BankAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final BorrowerRepository borrowerRepository;
    private final PennyDropProvider pennyDropProvider;
    private final AuditService auditService;

    public BankAccountServiceImpl(BankAccountRepository bankAccountRepository,
                                  BorrowerRepository borrowerRepository,
                                  PennyDropProvider pennyDropProvider,
                                  AuditService auditService) {
        this.bankAccountRepository = bankAccountRepository;
        this.borrowerRepository = borrowerRepository;
        this.pennyDropProvider = pennyDropProvider;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BankAccountResponse addBankAccount(BankAccountRequest request) {
        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        BankAccount account = new BankAccount();
        account.setBorrower(borrower);
        account.setAccountNumber(request.getAccountNumber());
        account.setIfscCode(request.getIfscCode());
        account.setBankName(request.getBankName());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setVerificationStatus(VerificationStatus.PENDING);

        BankAccount saved = bankAccountRepository.save(account);

        auditService.logAction("BankAccount", saved.getBankAccountId().toString(), "BANK_ACCOUNT_ADDED", null, "Account Added");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public BankAccountResponse verifyBankAccount(UUID bankAccountId) {
        BankAccount account = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        PennyDropProvider.PennyDropResult result = pennyDropProvider.verifyAccount(account.getAccountNumber(), account.getIfscCode());

        account.setPennyDropRef(result.getReferenceNumber());
        if (result.isVerified()) {
            account.setVerificationStatus(VerificationStatus.VERIFIED);
            if (result.getAccountHolderName() != null) {
                account.setAccountHolderName(result.getAccountHolderName());
            }
            auditService.logAction("BankAccount", bankAccountId.toString(), "BANK_VERIFIED", null, "Verified");
        } else {
            account.setVerificationStatus(VerificationStatus.FAILED);
            auditService.logAction("BankAccount", bankAccountId.toString(), "BANK_VERIFICATION_FAILED", null, "Failed");
        }

        BankAccount saved = bankAccountRepository.save(account);
        return mapToResponse(saved);
    }

    @Override
    public List<BankAccountResponse> getBorrowerBankAccounts(UUID borrowerId) {
        return bankAccountRepository.findByBorrower_Id(borrowerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BankAccountResponse mapToResponse(BankAccount account) {
        BankAccountResponse response = new BankAccountResponse();
        response.setBankAccountId(account.getBankAccountId());
        response.setBorrowerId(account.getBorrower().getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setIfscCode(account.getIfscCode());
        response.setBankName(account.getBankName());
        response.setAccountHolderName(account.getAccountHolderName());
        response.setVerificationStatus(account.getVerificationStatus());
        response.setPennyDropRef(account.getPennyDropRef());
        return response;
    }
}
