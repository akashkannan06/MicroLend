package com.microfinance.lending.service;

import com.microfinance.lending.dto.BankAccountRequest;
import com.microfinance.lending.dto.BankAccountResponse;

import java.util.List;
import java.util.UUID;

public interface BankAccountService {
    BankAccountResponse addBankAccount(BankAccountRequest request);
    BankAccountResponse verifyBankAccount(UUID bankAccountId);
    List<BankAccountResponse> getBorrowerBankAccounts(UUID borrowerId);
}
